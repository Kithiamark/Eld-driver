package com.example.elddriver.eld

enum class EldEventType {

    // Duty status changes (ON, OFF, DRIVING, SLEEPER)
    DUTY_STATUS,

    // Engine power or ECM related events
    ENGINE,

    // Periodic or triggered GPS checkpoints
    LOCATION,

    // App / system lifecycle events
    SYSTEM,
    
    // FMCSA Compliance (New)
    INTERMEDIATE,
    CHANGE_REQUEST,
    CERTIFICATION,
    LOGIN_LOGOUT,
    POWER,
    MALFUNCTION,
    DIAGNOSTIC
}

// Where the event originated from
enum class EldEventSource {

    // GPS / fused location provider
    GPS,

    // Bluetooth OBD / ECM hardware
    OBD,

    // Driver explicitly performed this action
    DRIVER,

    // App or OS generated
    SYSTEM
}
