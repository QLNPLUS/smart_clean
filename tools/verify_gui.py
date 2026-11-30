#!/usr/bin/env python3
"""GUI 端到端验证：造物品 -> 等回收 -> 开界面 -> 翻页 -> 取物 -> 校验槽位与背包。

用法：
    python tools/verify_gui.py --port 25594 --name 26.3-neoforge --probe

要求：该平台客户端已用 agenthelper 启动、已进世界、存档允许作弊（level.dat 里
allowCommands=1）。脚本会在世界里生成一份战利品，等 SmartClean 把它回收进回收站，
然后通过 /probe（可选）/click /slot-click 做真实点击验证。
"""
import argparse
import json
import time
import urllib.error
import urllib.parse
import urllib.request

opener = urllib.request.build_opener(urllib.request.ProxyHandler({}))


class Client:
    def __init__(self, port):
        # Windows 上不同平台的 agenthelper 监听地址不同：Fabric/Forge 走 127.0.0.1，
        # NeoForge 26.x 走 [::1]，两个都试一遍。
        self.bases = [f"http://127.0.0.1:{port}", f"http://[::1]:{port}"]
        self.base = self.bases[0]

    def _raw(self, path, params=None, timeout=30):
        last = None
        for base in self.bases:
            url = base + path
            if params:
                url += "?" + urllib.parse.urlencode(params)
            try:
                data = opener.open(url, timeout=timeout).read()
                self.base = base
                return data
            except Exception as exc:
                last = exc
        raise last

    def call(self, path, params=None, timeout=30):
        return self._raw(path, params, timeout).decode("utf-8", "replace")

    def js(self, path, params=None, timeout=30):
        return json.loads(self.call(path, params, timeout))

    def status(self):
        return self.js("/status")

    def command(self, text):
        try:
            return self.js("/command", {"cmd": text})
        except urllib.error.HTTPError as exc:
            if exc.code != 409:
                raise
            # 旧版 agenthelper（1.19.2）没有命令直通，改走聊天输入：T -> 输入 -> 回车。
            self.call("/key", {"code": 84})
            time.sleep(0.7)
            self.call("/type", {"text": text})
            time.sleep(0.5)
            self.call("/key", {"code": 257})
            time.sleep(1.0)
            return {"ok": True, "via": "chat"}

    def slots(self):
        return self.js("/slots")

    def trash_items(self):
        """回收站槽位（0..53）里非空的项。背包槽位从 54 开始，不能算进来。"""
        try:
            slots = self.slots().get("slots", [])
        except urllib.error.HTTPError as exc:
            if exc.code == 409:
                return []
            raise
        return [s for s in slots if not s["empty"] and s["index"] < 54]

    def screenshot(self, name):
        png = self._raw("/screenshot", {"name": name}, 40)
        return png[:4] == b"\x89PNG"


def wait_ingame(client, budget=180):
    deadline = time.time() + budget
    while time.time() < deadline:
        try:
            s = client.status()
            if s.get("inGame"):
                return s
        except Exception:
            pass
        time.sleep(6)
    return None


def spawn_loot(client, x, y, z):
    """在指定位置生成战利品，再让玩家走开，避免被自动拾取。"""
    client.command(f"/tp @s {x} {y} {z}")
    time.sleep(1.0)
    client.command(f"/loot spawn {x} {y} {z} loot minecraft:chests/simple_dungeon")
    time.sleep(0.5)
    client.command(f"/tp @s {x + 30} {y} {z}")
    time.sleep(1.0)
    # 默认周期是 6000 tick（5 分钟），测试等不起，用手动回收命令立即触发。
    client.command("/smartclean collect")
    time.sleep(1.5)


def open_gui(client):
    client.command("/smartclean gui")
    time.sleep(2.5)
    return client.status().get("screen")


def wait_until_trashed(client, budget=90):
    deadline = time.time() + budget
    while time.time() < deadline:
        items = client.trash_items()
        if items:
            return items
        time.sleep(8)
    return []


def probe(client):
    try:
        return client.js("/probe")
    except Exception:
        return None


def click(client, x, y, button=0):
    return client.js("/click", {"x": x, "y": y, "button": button})


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--port", type=int, required=True)
    ap.add_argument("--name", required=True)
    ap.add_argument("--probe", action="store_true", help="该平台 agenthelper 支持 /probe")
    args = ap.parse_args()

    client = Client(args.port)
    report = {"platform": args.name, "steps": {}}

    status = wait_ingame(client)
    if not status:
        print(json.dumps({"platform": args.name, "error": "client not in game"}, ensure_ascii=False))
        return 1
    report["steps"]["in_game"] = True
    report["window"] = status.get("window")

    # 关掉可能残留的界面：先开一次再关不可靠，直接靠重新打开界面前的状态判断
    # 无论当前在什么界面，都重新打开回收站：物品进站后只有 120 秒保留期，
    # 界面没开就读不到槽位，会让验证误判成"没回收"。
    screen = open_gui(client)
    report["steps"]["gui_opened"] = screen

    # 造物品：war loot -> 等回收
    spawn_loot(client, 100, 100, 100)
    items = wait_until_trashed(client)
    report["steps"]["swept_into_trash"] = len(items)
    if not items:
        report["steps"]["op_check"] = client.command("/time set day")
        print(json.dumps(report, ensure_ascii=False))
        return 2
    report["trash_before"] = items[:3]

    # 翻页（仅在支持 /probe 的平台做数值校验）
    if args.probe:
        p0 = probe(client)
        report["page_before"] = p0.get("page") if p0 else None
        if p0:
            click(client, p0["buttonRightX"] + 7, p0["buttonTop"] + 16)
            time.sleep(1.8)
            p1 = probe(client)
            report["page_after_next"] = p1.get("page") if p1 else None
            click(client, p1["buttonLeftX"] + 7, p1["buttonTop"] + 16)
            time.sleep(1.8)
            p2 = probe(client)
            report["page_after_prev"] = p2.get("page") if p2 else None

    # 取物：点第一个非空槽
    target = items[0]
    before = len(items)
    # Shift 点击走 quickMoveStack，服务端直接把物品放进背包，不用手持光标再摆一次
    click_result = client.js("/slot-click", {"index": target["index"], "shift": 1})
    report["slot_click"] = click_result
    # 事件驱动的同步应该在下一次渲染/tick 就反映出来，这里按 0.1s 粒度采样，
    # 量出"点击 -> 槽位数量变化"的实际耗时。
    start = time.time()
    first_change_ms = None
    for _ in range(40):
        if len(client.trash_items()) < before:
            first_change_ms = int((time.time() - start) * 1000)
            break
        time.sleep(0.1)
    report["sync_latency_ms"] = first_change_ms
    time.sleep(1.0)
    after = client.trash_items()
    report["steps"]["trash_before"] = before
    report["steps"]["trash_after"] = len(after)
    report["steps"]["slot_emptied"] = len(after) < before
    report["inventory"] = client.command("/data get entity @s Inventory")

    report["screenshot"] = client.screenshot(f"verify-{args.name}.png")
    print(json.dumps(report, ensure_ascii=False, indent=2))
    return 0 if report["steps"].get("slot_emptied") else 3


if __name__ == "__main__":
    raise SystemExit(main())
