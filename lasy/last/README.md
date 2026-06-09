# Simple Chatbot (Spring Boot + Angular)

This project contains:
- Spring Boot backend with Spring AI Azure OpenAI integration
- In-memory conversation memory per `sessionId`
- Angular UI (`ui-angular`) for chat interaction

Frontend target in this setup is Angular 17 (works with Node.js 18+).

## Backend API

`POST /api/chat`

Request body:

```json
{
  "sessionId": "your-session-id",
  "message": "Hello"
}
```

Response body:

```json
{
  "sessionId": "your-session-id",
  "reply": "Hi!"
}
```

## Required environment variables

- `OPENAI_API_KEY`
- `AZURE_OPENAI_CHAT_DEPLOYMENT` (optional if default is valid)
- `APP_CORS_ALLOWED_ORIGIN` (optional, default `http://localhost:4200`)

## Run backend

```powershell
cd C:\Workspace\zzzz\lasy\last
$env:OPENAI_API_KEY="your-key"
$env:AZURE_OPENAI_CHAT_DEPLOYMENT="your-deployment"
.\mvnw.cmd spring-boot:run
```

## Run frontend

```powershell
cd C:\Workspace\zzzz\lasy\last\ui-angular
npm install
npm start
```

Optional frontend build check:

```powershell
cd C:\Workspace\zzzz\lasy\last\ui-angular
npm run build
```

Open `http://localhost:4200`.

