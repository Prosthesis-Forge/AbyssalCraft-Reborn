// Read-only audits of the documents and of the built jars. Applied by every node script.
fun audit(name: String, script: String, about: String) = tasks.register<Exec>(name) {
    group = "verification"
    description = about
    workingDir(rootProject.projectDir)
    commandLine("node", "scripts/$script")
}

val auditDocs = audit("auditDocs", "audit_docs.js", "Checks the index and the links of the design documents.")
val auditJars = audit("auditJars", "audit_release_jars.js", "Checks the production jars of all versions, which must be built before.")

tasks.register("releaseAudit") {
    group = "verification"
    description = "Runs all audits for a release."
    dependsOn(auditDocs, auditJars)
}
