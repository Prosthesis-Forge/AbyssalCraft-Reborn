// Read-only audits of the repository, attached to every node's `check`. Applied by both node scripts.
val auditCompat = tasks.register<Exec>("auditCompat") {
    group = "verification"
    description = "Audits loader-import boundaries and the platform fork manifest."
    workingDir(rootProject.projectDir)
    commandLine("node", "scripts/audit_compat.js")
}

val auditNecronomiconTitles = tasks.register<Exec>("auditNecronomiconTitles") {
    group = "verification"
    description = "Audits localized Necronomicon entry titles for missing or duplicate text."
    workingDir(rootProject.projectDir)
    commandLine("node", "scripts/audit_necronomicon_titles.js")
}

tasks.register<Exec>("releaseAudit") {
    group = "verification"
    description = "Runs the read-only release audits against existing production jars."
    workingDir(rootProject.projectDir)
    commandLine("node", "scripts/run_release_audit.js")
}

tasks.named("check") { dependsOn(auditCompat, auditNecronomiconTitles) }
