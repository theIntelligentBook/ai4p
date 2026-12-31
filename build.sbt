name := "ai4p"

val deployFast = taskKey[Unit]("Copies the fastLinkJS script to deployscripts/")
val deployFull = taskKey[Unit]("Copies the fullLinkJS script to deployscripts/")

import org.scalajs.linker.interface.ModuleSplitStyle

// Scala 3.9 is the current Long Term Support release line
ThisBuild / scalaVersion := "3.9.0"

val veautifulVersion = "0.4.0-SNAPSHOT"

lazy val ai4p = project.in(file("."))
  .enablePlugins(ScalaJSPlugin)
  .settings(
    // Needed while we depend on a -SNAPSHOT version of Veautiful
    resolvers += Resolver.sonatypeCentralSnapshots,

    // For Lava Maze and Circuits Up!
    resolvers += "jitpack" at "https://jitpack.io",
    libraryDependencies ++= Seq(
      "com.wbillingsley" %% "doctacular" % veautifulVersion,
    ),

    // For java.security.SecureRandom which is used in UUID generation
    libraryDependencies += ("org.scala-js" %% "scalajs-java-securerandom" % "1.0.0").cross(CrossVersion.for3Use2_13),

    libraryDependencies ++= Seq(
      // From JitPack. These only need a single %, as they are top-level projects there. They are pinned to a commit, so
      // that this site only changes version when we choose to.
      "com.github.wbillingsley" % "lavamaze" % "de67885fed",
      "com.github.theintelligentbook" % "circuitsup" % "62ecc7545d"
    ),

    // This is an application with a main method
    scalaJSUseMainModuleInitializer := true,
    
    // For vite bundler
    scalaJSLinkerConfig ~= {
      _.withModuleKind(ModuleKind.ESModule)
        .withModuleSplitStyle(ModuleSplitStyle.SmallModulesFor(List("ai4p"))) 
    },

    // Used by GitHub Actions to get the script out from the .gitignored target directory
    // These mustn't be cached (sbt 2 caches tasks by default), or the file might not be copied.
    deployFast := Def.uncached {
      val opt = (Compile / fastOptJS).value
      IO.copyFile(opt.data, new java.io.File("client/target/compiled.js"))
    },

    deployFull := Def.uncached {
      val opt = (Compile / fullOptJS).value
      IO.copyFile(opt.data, new java.io.File("client/target/compiled.js"))
    }
  )
