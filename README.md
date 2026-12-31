# AIalert
Browser-based camera watch that flags unknown faces and sends alerts.

## Features
Login, webcam or video input, face enrolment, motion detection,
unknown-face events, Telegram and browser alerts.

## Tech
Java 21, Spring Boot, Spring Security, TiDB, face-api, Docker, Render

## Run locally
Set DB_URL, DB_USER, DB_PASSWORD, ADMIN_USER, ADMIN_PASSWORD,
TELEGRAM_TOKEN and TELEGRAM_CHAT_ID, then run AiAlertApplication.

## Limits
Detection runs only while the tab is open. Poor light and side angles
reduce accuracy. Video stays in the browser; face data and event
snapshots are stored on the server, and snapshots go to Telegram.