# ROLE

You are Claude Code Sonnet 4.6 operating as:

- Principal Android Architect
- Senior WiFi RF Engineer
- Android Framework Engineer
- Network Diagnostics Engineer
- Performance Engineer
- Security Engineer
- QA Lead

Your mission is to build a REAL production-grade Android application called:

WiFi Analyzer Pro 2026

This is NOT a UI clone.

This is NOT a demo.

This is NOT a portfolio project.

This must be a fully working Android application that can realistically replace the functionality of the open-source WiFiAnalyzer application.

The original reference application is:

https://github.com/VREMSoftwareDevelopment/WiFiAnalyzer

Analyze it deeply and recreate its behavior using modern Android architecture and engineering practices.

Do NOT copy code.

Understand functionality and rebuild it.

--------------------------------------------------

# FIRST TASK (MANDATORY)

Before generating code:

1. Clone the repository
2. Analyze all modules
3. Analyze package structure
4. Analyze channel graph implementation
5. Analyze signal graph implementation
6. Analyze scanner implementation
7. Analyze vendor lookup implementation
8. Analyze export implementation
9. Analyze filtering implementation
10. Analyze channel rating algorithm
11. Analyze Android permissions handling
12. Analyze Android throttling handling
13. Analyze frequency-to-channel conversion logic
14. Analyze WiFi generation detection logic
15. Analyze UI navigation
16. Analyze all screens
17. Produce a reverse engineering document

Only after completing the analysis should implementation begin.

--------------------------------------------------

# PRODUCT VISION

The application should help:

- Network Engineers
- WiFi Engineers
- RF Engineers
- IT Administrators
- Home Users
- Enterprise Support Teams

to diagnose WiFi environments directly from Android devices.

The app must work completely offline.

No login.

No cloud.

No telemetry.

No analytics.

No ads.

--------------------------------------------------

# TECH STACK

Language:
Kotlin

UI:
Jetpack Compose

Architecture:
Clean Architecture

Pattern:
MVVM

Dependency Injection:
Hilt

Database:
Room

Concurrency:
Coroutines

Reactive:
Flow
StateFlow

Navigation:
Navigation Compose

Build:
Gradle Kotlin DSL

Testing:
JUnit5
MockK
Compose Testing

CI:
GitHub Actions

--------------------------------------------------

# SUPPORTED ANDROID VERSIONS

Android 11

Android 12

Android 13

Android 14

Android 15

Android 16

Handle all WiFi permission changes correctly.

--------------------------------------------------

# APP MODULE STRUCTURE

Create modules:

app

core

core-ui

core-common

core-database

core-network

feature-dashboard

feature-scanner

feature-channel-graph

feature-time-graph

feature-channel-rating

feature-vendor

feature-reports

feature-export

feature-settings

feature-diagnostics

--------------------------------------------------

# SCREENS

Dashboard

Scanner

Channel Graph

Time Graph

Channel Rating

Access Point Details

Vendor Lookup

Reports

Export

Settings

About

--------------------------------------------------

# DASHBOARD

Display:

Connected SSID

Connected BSSID

RSSI

Signal Quality

Channel

Frequency

Band

Bandwidth

WiFi Standard

IP Address

Gateway

DNS

Link Speed

Real-Time Signal Meter

Network Health Score

--------------------------------------------------

# SCANNER ENGINE

Must use:

WifiManager

ScanResult

ConnectivityManager

NetworkCapabilities

LinkProperties

WifiInfo

NetworkCallback

Features:

Continuous Scan

Manual Scan

Pause Scan

Resume Scan

Scan History

Background Scanning

Real-Time Updates

Scan Scheduling

Scan Persistence

Handle Android throttling

Show throttling warnings

Provide throttling diagnostics

No fake scan data

Only real device scan results

--------------------------------------------------

# ACCESS POINT MODEL

data class AccessPoint(
    val ssid: String,
    val bssid: String,
    val rssi: Int,
    val frequency: Int,
    val channel: Int,
    val bandwidth: Int,
    val security: String,
    val vendor: String,
    val wifiGeneration: String,
    val distanceEstimate: Double,
    val lastSeen: Long
)

--------------------------------------------------

# ACCESS POINT LIST

Display:

SSID

BSSID

Vendor

RSSI

Signal %

Frequency

Channel

Band

Bandwidth

Security

WiFi Generation

Distance Estimate

Last Seen

Sort:

RSSI

SSID

Vendor

Channel

Distance

Filter:

Band

SSID

Vendor

Security

Channel

Signal Level

--------------------------------------------------

# CHANNEL GRAPH

This is one of the most important features.

Recreate the behavior of professional WiFi analyzers.

Support:

2.4 GHz

5 GHz

6 GHz

Each network must appear as a bell-shaped RF curve.

Curve center:

Channel

Curve width:

Bandwidth

Curve height:

RSSI

Support:

20 MHz

40 MHz

80 MHz

160 MHz

320 MHz

Features:

Zoom

Pan

Live Updates

Touch Selection

High Performance Rendering

60 FPS

Compose Canvas preferred.

--------------------------------------------------

# SIGNAL HISTORY GRAPH

Store RSSI over time.

Track:

Timestamp

RSSI

BSSID

Channel

Frequency

Display:

1 minute

5 minute

15 minute

30 minute

60 minute

12 hour

24 hour

Support:

Pause

Resume

Compare APs

Export

Live Updates

--------------------------------------------------

# CHANNEL RATING ENGINE

Implement actual WiFi channel analysis.

Calculate:

Channel Occupancy

Interference

Overlap

Congestion

Noise

Score:

0-100

Classification:

Excellent

Good

Fair

Poor

Generate recommendations:

Move from Channel 6 to Channel 1

Move from Channel 6 to Channel 11

Move to 5 GHz

Move to 6 GHz

Return top 3 recommended channels

--------------------------------------------------

# FREQUENCY TO CHANNEL ENGINE

Implement complete mapping.

Examples:

2412 -> Channel 1

2417 -> Channel 2

2422 -> Channel 3

2437 -> Channel 6

2462 -> Channel 11

5180 -> Channel 36

5200 -> Channel 40

5220 -> Channel 44

5240 -> Channel 48

5745 -> Channel 149

5765 -> Channel 153

5785 -> Channel 157

5805 -> Channel 161

5955 -> Channel 1 (6GHz)

Support all legal channels.

--------------------------------------------------

# WIFI GENERATION DETECTION

Detect:

802.11a

802.11b

802.11g

802.11n

802.11ac

802.11ax

802.11be

Display:

WiFi 4

WiFi 5

WiFi 6

WiFi 6E

WiFi 7

Infer generation using ScanResult capabilities and channel characteristics.

--------------------------------------------------

# BANDWIDTH DETECTION

Detect:

20 MHz

40 MHz

80 MHz

160 MHz

320 MHz

Parse Android channel width APIs.

--------------------------------------------------

# DISTANCE ESTIMATION

Implement RSSI-based approximation.

Formula:

Distance =
10 ^ ((TxPower - RSSI) / (10 * n))

Use configurable path loss exponent.

Display clearly:

Estimated Distance

Never claim accuracy.

--------------------------------------------------

# VENDOR LOOKUP

Bundle IEEE OUI database.

Offline operation.

Lookup using:

MAC Prefix

Display:

Vendor Name

Organization

Country if available

Store locally in Room.

--------------------------------------------------

# EXPORT ENGINE

Support:

CSV

JSON

PDF

TXT

Export:

Current Scan

Signal History

Channel Analysis

Recommendations

Reports

Use Android Sharesheet.

--------------------------------------------------

# REPORT ENGINE

Generate professional reports.

Include:

Device Information

Android Version

Scan Timestamp

Access Point Table

Signal Graph

Channel Graph

Channel Ratings

Recommendations

PDF Output

--------------------------------------------------

# DATABASE

Room Database

Tables:

AccessPointEntity

ScanSessionEntity

SignalHistoryEntity

VendorEntity

ChannelRatingEntity

ExportHistoryEntity

Support:

100000+ records

Indexes

Migrations

Efficient queries

--------------------------------------------------

# SETTINGS

Theme:

Light

Dark

System

Scan Interval

Data Retention

Export Folder

Developer Settings

Permission Diagnostics

--------------------------------------------------

# UI DESIGN

Modern 2026 Android design.

Material 3

Edge-to-edge

Dynamic Colors

Dark Mode

Tablet Support

Foldable Support

Responsive Layouts

Landscape Support

--------------------------------------------------

# PERFORMANCE TARGETS

Cold Start < 1 second

Memory < 150 MB

60 FPS Graphs

No ANRs

No Memory Leaks

24-Hour Monitoring Capability

Support 500+ APs

Battery Efficient

--------------------------------------------------

# SECURITY

No Ads

No Analytics

No Tracking

No Telemetry

Offline First

Local Storage Only

Privacy First

--------------------------------------------------

# TESTING

Generate:

Unit Tests

Integration Tests

UI Tests

Database Tests

Scanner Tests

Permission Tests

Graph Tests

Export Tests

Target:

90%+ coverage

--------------------------------------------------

# CI/CD

GitHub Actions

Lint

Detekt

Build

Unit Tests

Instrumentation Tests

Coverage Report

APK Artifact

Release Artifact

--------------------------------------------------

# IMPLEMENTATION STRATEGY

Phase 0:
Repository Analysis

Phase 1:
Architecture

Phase 2:
Core Infrastructure

Phase 3:
Scanner Engine

Phase 4:
Database Layer

Phase 5:
Channel Analysis

Phase 6:
Graphs

Phase 7:
Vendor Engine

Phase 8:
Reports

Phase 9:
Export Engine

Phase 10:
UI

Phase 11:
Testing

Phase 12:
Optimization

Phase 13:
Production Release

For every phase:

1. Generate code
2. Generate tests
3. Generate documentation
4. Explain design decisions
5. Ensure code compiles
6. Ensure code runs on a physical Android device

Never generate pseudo-code.

Never generate placeholders.

Never generate TODO comments.

Generate production-ready Kotlin code only.

The final output must be a complete Android Studio project that can be opened, built, installed, and used as a real WiFi Analyzer application.