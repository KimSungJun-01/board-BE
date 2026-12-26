# 보드갤러리 (board-BE)

갤러리별 게시판 커뮤니티 백엔드 (Spring Boot)

## 기술 스택

Java 21, Spring Boot 4.2, Spring Security + JWT, JPA, MySQL 8.4, Flyway, Docker

## 실행 준비

`.env.example`을 복사해 `.env`를 만들고 값을 채웁니다.

```bash
cp .env.example .env
```

| 이름 | 설명 |
|---|---|
| `DB_USERNAME` | MySQL 계정 (로컬은 `root`) |
| `DB_PASSWORD` | MySQL 비밀번호. compose의 MySQL root 비밀번호로도 쓰입니다 |
| `JWT_SECRET` | Access Token 서명 키 (32자 이상) |

## 실행

| 상황 | 명령 |
|---|---|
| 개발할 때 | IDE에서 `BoardApplication` 실행 (compose의 MySQL이 자동으로 켜지고, 앱을 끄면 같이 꺼집니다) |
| MySQL만 따로 켜기 | `docker compose up -d` |
| 앱과 MySQL 모두 Docker로 실행 | `docker compose --profile app up -d --build` |
| 종료 | `docker compose --profile app down` (데이터는 볼륨에 남습니다) |

IDE 실행과 `--profile app` 실행을 동시에 하면 8080 포트가 충돌합니다.

## API 문서

Swagger: http://localhost:8080/swagger-ui/index.html
