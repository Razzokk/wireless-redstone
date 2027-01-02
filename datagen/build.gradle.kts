import mod.gradle.Mod

plugins {
	id("loader")
	alias(libs.plugins.loom)
}

dependencies {
	minecraft(libs.minecraft)

	mappings(loom.layered {
		officialMojangMappings()
		parchment("${libs.parchment.get().module}-${libs.versions.minecraft.get()}:${libs.versions.parchment.get()}@zip")
	})

	modImplementation(libs.fabric.loader)
	modImplementation(libs.fabric.api)
	implementation(project(":fabric", "namedElements"))
}

loom {
	val aw = project(":fabric").file("src/main/resources/${Mod.ID}.classtweaker")
	if (aw.exists()) accessWidenerPath.set(aw)
	enableTransitiveAccessWideners.set(true)
}

fabricApi {
	configureDataGeneration {
		val common = project(":common")
		val generatedResources = common.file("src/generated/resources")

		outputDirectory = generatedResources
		strictValidation = true
		addToResources = false
	}
}
