ThisBuild / scalaVersion := "3.3.4"
ThisBuild / version := "1.0.0"

lazy val root = (project in file("."))
  .settings(
    name := "PRG2104-A2",
    Compile / mainClass := Some("a2.Main"),
    scalacOptions ++= Seq(
      "-Wunused:all",
      "-deprecation",
      "-feature"
    ),
    libraryDependencies += "org.scalameta" %% "munit" % "1.0.0" % Test
  )
