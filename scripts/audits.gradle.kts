// Read-only audits of the documents and of the built jar. Applied by every node script.
fun audit(name: String, about: String, vararg command: String) = tasks.register<Exec>(name) {
    group = "verification"
    description = about
    workingDir(rootProject.projectDir)
    commandLine("node", *command)
}

val auditDocs = audit("auditDocs", "Checks the index and the links of the design documents.", "scripts/audit_docs.js")
val auditJar = audit("auditJar", "Checks the production jar of this version.", "scripts/audit_release_jars.js", project.name)
auditJar.configure { dependsOn("assemble") }

tasks.register("releaseAudit") {
    group = "verification"
    description = "Runs all audits for a release."
    dependsOn(auditDocs, auditJar)
}
