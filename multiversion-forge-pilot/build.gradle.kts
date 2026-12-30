plugins { java }
tasks.register<Sync>("exportSmartClean") {
    from(sourceSets.main.get().java)
    into(layout.buildDirectory.dir("smartclean-export"))
}
