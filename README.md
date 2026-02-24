# AI Smart Identifier
A sample Android application demonstrating real-time object detection, camera stream processing, and dynamic UI overlays.

## Key Features
* Real-time Object Detection: Uses ML Kit's Stream Mode to analyze camera frames at high speed.

* Object Tracking: Automatically assigns IDs to objects and follows them across the screen.

* Dynamic UI Overlay: Custom Canvas implementation to draw bounding boxes that track detected items.

* Reactive State: Built with Jetpack Compose, updating the UI layer instantly as the AI "brain" finds new data.

* Modern Permissions: Integrated ActivityResultLauncher for Camera access handling.

## Tech Stack & Architecture
* UI Framework: Jetpack Compose (Declarative UI).

* Camera Engine: CameraX (Analysis & Preview use cases).

* AI Engine: Google ML Kit (Object Detection).

* Language: Kotlin 

* State Management: Compose State (MutableState/Recomposition).