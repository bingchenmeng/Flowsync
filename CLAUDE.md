# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project overview

A full-stack learning project ("FlowSync", `com.flowsync.backend`) with two independent apps:

- `backend/` — Spring Boot 3.5.3 (Java 17) REST API
- `frontend/` — Vue 3 + Vite + Element Plus SPA

There is no shared build; each app is developed and run separately.

## Commands

### Backend (`backend/`)

```sh
./mvnw spring-boot:run       # run the API (defaults to port 8080)
./mvnw test                  # run all tests
./mvnw test -Dtest=ClassName#methodName   # run a single test
./mvnw clean package         # build the jar
```

### Frontend (`frontend/`)

```sh
npm install
npm run dev       # Vite dev server
npm run build     # production build
npm run preview   # preview the production build
```

No lint or test scripts are configured for the frontend.

## Architecture

- Backend follows a standard Controller → Service → Entity layering under `com.flowsync.backend`. There is no persistence layer yet — `ProjectService` returns an in-memory hardcoded list, so DB-backed features need to be added from scratch (no repository/JPA setup exists).
- `CorsConfig` allows all origins/methods/headers for `/**` — this is dev-only and should be tightened before anything resembling production use.
- Frontend API calls go through `frontend/src/api/*.js`, which wrap an axios instance (`frontend/src/api/project.js`) hardcoded to `http://localhost:8080`. Add new backend endpoints as new functions in this directory rather than calling axios directly from components.
- Routing is defined centrally in `frontend/src/router/index.js` (Vue Router, lazy-loaded views). New pages go in `frontend/src/views/` and need a route entry there; `App.vue` renders the side menu (`el-menu`) and `RouterView` and is the single layout shell for all pages.
- Element Plus is registered globally in `main.js` (`app.use(ElementPlus)`), so components use `<el-*>` tags and `ElMessage`/etc. without per-component imports of the plugin itself (icon components still need explicit import from `@element-plus/icons-vue`).
- The `@` import alias resolves to `frontend/src`.

## Known quirks

- `vue-router` and `axios` are declared in the **repository root** `package.json`/`node_modules` (`大二小学期项目/package.json`), not in `frontend/package.json`, even though `frontend/src` imports them directly. If frontend dependency resolution seems broken, check the root `node_modules` first before assuming a package is missing.
- UI text, code comments, and commit content in this repo are primarily in Chinese; match that when editing existing files.
