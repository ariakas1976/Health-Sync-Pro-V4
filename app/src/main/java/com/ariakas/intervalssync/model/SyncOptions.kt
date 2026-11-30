package com.ariakas.intervalssync.model
data class SyncOptions(
  val strava: Boolean = true,
  val runalyzeActivities: Boolean = true,
  val runalyzeHealth: Boolean = true,
  val drive: Boolean = false,
  val driveUri: String = ""
)
