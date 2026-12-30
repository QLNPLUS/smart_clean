# Optional Bubble Anyway notices (1.0.13)

SmartClean can now present short notices as bubbles on a compatible client. Neither Bubble Anyway nor Sightplane UI Library is required by SmartClean. Players without the integration keep the existing chat or actionbar text, including configured templates, gradients and styles. With Bubble enabled, its renderer controls typography and the optional Sightplane skin. No SmartClean client-only class, second packet or custom network channel is introduced.

## Which messages can become bubbles?

* Automatic announcements: countdown, collection, per-item sweep and expiry/purge. The existing announcement switch, templates, recipients and chat/actionbar setting still apply.
* Trash bag: collect feedback goes only to its user; purge goes to the original set of recipients.
* Player command results: collect (including an empty result), purge and reload. Minecraft still owns command permissions, feedback gamerules and admin broadcasts. Help, status, console output, logs and player-authored chat are not intercepted.

## Interoperability

The visible component is appended unchanged after a zero-width sibling carrying the v1 insertion marker. The event ID is minted once for broadcast and is not derived from player identity. The marker is presentation metadata, never an authorization/click instruction. A receiver must not search inside arbitrary (e.g. administrator-echo or user chat) components.

Production artifacts contain no test mod or QA scripts. Run the independent native packet contract with:

    ./gradlew -I tools/check-notice.gradle noticeContract --offline

This target verifies packet encoding inside a real isolated NeoForge server because its registry codec requires loader bootstrap. Before the first run, set up an accepted EULA in build/notice-server as you would for a development server, and bind its server.properties to 127.0.0.1. The test never opens the production world.
