============================================================
 konacard — 회사 표준 Spring Boot 2.1.8 시작 템플릿 (신입 토이용)
============================================================

이 폴더는 "빈 시작점"이다. 토이 프로젝트는 이 템플릿을 복제해 시작한다.
자세한 단계는 가이드 문서(신입사원_Spring토이_MSA_v1.html)의 Day 1~2를 따른다.

------------------------------------------------------------
[ 이 템플릿이 이미 해주는 것 — 직접 안 만들어도 됨 ]
------------------------------------------------------------
 - 로그 + 추적ID(correlationId): 공통 logger 라이브러리가 자동.
     log.info("...") 만 찍어도 로그 앞에 T[...] 가 붙는다.
 - 들어온 요청/나가는 호출 로그도 공통 필터가 자동으로 남긴다.
 - RestTemplate(@EnableRestTemplate), Swagger, Actuator(/health,/shutdown),
   Graceful Shutdown, Undertow, ID 채번기(SequenceIdGenerator) 세팅 완료.
 * 설정 형식: application.properties(+application-base.properties) + logback.xml
   (application.yml / logback-spring.xml 이 아니다. git/build-info 는 제외했다.)

------------------------------------------------------------
[ 시작하는 법 (요약) ]
------------------------------------------------------------
 1) 이 템플릿을 3벌 복제 → van-service / payment-service / clr-service
 2) 복제본마다 아래 4가지만 바꾼다
      - settings.gradle  : rootProject.name = 'van-service'   (각 서비스명)
      - 패키지           : com.kona.konacard → com.example.van  (payment/clr 동일)
      - server.port      : 8081 / 8082 / 8083  (application-base.properties)
      - DB 스키마        : VAN_OWNER / PAY_OWNER / CLR_OWNER  (application-base.properties)
 3) 도메인 코드(엔티티/서비스/컨트롤러 등)는 가이드 Day 3~8 보고 직접 작성

------------------------------------------------------------
[ 빌드 ]
------------------------------------------------------------
 - 빌드: Gradle 4.5+ / JDK 1.8
 - 명령(프로젝트 폴더에서):   gradle clean bootJar -x test
     · IntelliJ 를 쓰면 오른쪽 Gradle 패널 → Tasks → build → bootJar 더블클릭
     · 결과물: build/libs/*.jar
 - 의존성은 사내 nexus(nexus2.konaserver.com 등)에서 받는다(사내망 필요).
   commonlibs 는 konasldev 에 있는데 느릴 수 있으니, 처음 빌드는 시간이 좀 걸린다.

------------------------------------------------------------
[ 실행 (WSL/리눅스 배포) — 가이드 Day 10 ]
------------------------------------------------------------
 - 설정은 jar 안에 안 넣고 서버의 cfg/ 에서 읽는다.
   bin/start.sh 가 -Dspring.config.location=classpath:/,file:cfg/ 로 띄운다.
 - bin/start.sh / stop.sh / health.sh 사용. 상단 SERVICE_NAME/PORT 만 서비스에 맞게 바꾼다.
 - health 확인: curl http://localhost:8080/health   (base-path=/ 라 /actuator 아님)

------------------------------------------------------------
[ 헷갈리면 가이드의 "부록 ③ 자주 마주치는 에러" 표를 먼저 본다 ]
------------------------------------------------------------
