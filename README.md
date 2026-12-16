# SPRING PLUS

## Level.0

필수 기능 구현 전, 설정 관련 문제를 해결합니다.

**JWTUtil이 secretKey에 대한 설정값을 주입받지 못하여 빈이 생성되지 못한 문제를 해결하였습니다.**  
로컬 프로필에 secretKey를 기재하여 로컬 환경에 한하여 secretKey를 따로 설정할 필요 없도록 하였습니다.

**datasource 관련 설정들을 추가하였습니다.**  
build.gradle에 H2 의존성이 있으므로 따로 설정하지 않아도 H2로 자동으로 설정되지만  
MySQL 의존성 또한 존재하여 H2는 테스트용으로 판단하고 MySQL로 datasource 관련 설정들을 진행하였습니다.  

MySQL을 쉽게 띄우고 지우기 위해 도커를 선택하였고 .yml로 DB 환경 구축을 편하게 하기 위해  
docker-compose.yml을 선택하여 MySQL 컨테이너를 띄웠습니다.  
우선 영속적으로 저장되어야 할 데이터가 보이지 않아 볼륨은 추가하지 않았습니다.

**JPA ddl-auto를 추가하였습니다.**  
DB에 테이블이 생성되지 않았으므로 추가해주기 위해 ddl-auto를 추가하였습니다.  
빠른 개발 및 확인을 위해 우선 ddl-auto를 사용하였고 이후 필요시 flyway와 같은 마이그레이션 툴로 변경합니다.

로컬에서 쿼리 로깅을 보기 위해 org.hibernate.SQL에 대한 로깅 레벨을 debug로 설정하였고  
바인딩된 파라미터 또한 볼 수 있도록 설정하였습니다.

## Level.1

1. @Transactional의 이해  
기존 코드는 클래스에 @Transactional(readOnly=true)이 걸려있어 모든 트랜잭션이 읽기 전용으로 열렸습니다.  
이로 인해 할 일 저장 시, INSERT 쿼리가 막혀 에러가 터졌습니다. (Connection is read-only. Queries leading to data modification are not allowed)  
이를 해결하기 위해 조회가 아닌 저장 메서드에 @Transactional을 붙여 일반 트랜잭션으로 열리도록 하였습니다.


2. JWT의 이해  
우선 User에 nickname이 필요하므로 엔티티의 필드 및 생성자에 추가하였습니다.  
이후 JWTUtil의 토큰 생성 부분에서 nickname claim을 하나 추가하여 프론트엔드에서 JWT로 nickname을 꺼낼 수 있도록 하였습니다.  
JwtFilter, AuthUser, AuthUserArgumentResolver에서도 nickname을 추가하여 서버도 JWT에서 nickname을 꺼내 사용할 수 있도록 하였습니다.


3. JPA의 이해  
weather, 수정일 기준 기간 검색을 위해 기존 JPQL을 변경하였습니다.  
TodoSearchCondition(ModelAttribute)을 통해 weather, 시작일, 종료일을 받고,  
weather의 경우 null이나 공백일 경우 null로, 시작-종료일의 경우 LocalDate를 LocalDateTime으로 변경하여 컬럼과 타입을 맞춰 비교할 수 있도록 하였습니다.  
이후 기존 JPQL에서 (:weather IS NULL OR t.weather = :weather) 형식으로 null일 경우 건너뛰고 있을 경우 검색 조건으로 사용하였습니다.


4. 컨트롤러 테스트의 이해  
기존 컨트롤러 테스트에서 mockMVC의 응답 상태 코드 및 바디에서 잘못 작성된 부분을 수정하였습니다.  
테스트 실패 로그를 확인하여 상태코드의 실제값과 기대값이 다르다는 것을 확인하고 OK를 BAD_REQUEST로 변경하였습니다.  
이후 응답 바디에서도 OK.name(), OK.value()를 BAD_REQUEST.name(), BAD_REQUEST.value()로 변경하였습니다.


5. AOP의 이해  
기존에 잘못 작성된 포인트컷과 실행시점을 수정하였습니다.  
@After -> @Before로 변경하고 포인트컷을 changeUserRole()의 경로로 변경하였습니다.


## Level.2

6. JPA Cascade  
Manager<->Todo 양방향 연관관계에서 저장을 한 번에 편리하게 하기 위해 cascade를 도입하였습니다.  
요구사항에서 저장만 요구하고 있으므로 CascadeType.PERSIST로 적용하였고, 이미 생성자에서 양쪽을 맞춰주고 있기에 따로 편의 메서드는 구현하지 않았습니다.


7. N+1  
기존 댓글 조회시에 JPQL은 일반 Join만 수행하고 따로 User를 가져오지 않아 이후 User 접근 마다 쿼리 발생으로 N+1문제가 발생합니다.  
이를 막기 위해 Fetch Join을 통해 첫 조회 시 User까지 모두 끌고와서 N+1문제를 해결했습니다.
Comment의 경우 user_id가 이미 null 불가이기에 따로 Left Join을 설정하진 않았습니다.


8. QueryDSL
기존에 JPQL로 작성된 findByIdWithUser를 QueryDSL로 변경하였습니다.  
Fetch Join을 사용하여 Join된 User까지 같이 끌고와 이후 응답 DTO 생성 시 추가 쿼리가 나가는 것을 방지하였습니다.


9. Spring Security  
기존에 JwtFilter에서 수행했던 인증/인가를 Spring Security를 도입하여 변경하였습니다.  
JwtFilter는 토큰이 존재하면 Authentication 객체를 만들어 넘기고 없으면 그냥 넘기는 구조로, 이후 AuthorizationFilter에 의해서 걸러지게 하였습니다.  
<br>
에러 응답의 경우 필터에서 직접 응답하지 않고 우선 넘긴 후 AuthorizationFilter에서 걸러져
인증/인가 예외로 번역된 후 커스텀 AuthenticationEntryPoint/AccessDeniedHandler가 처리하도록 하였습니다.  
<br>
응답의 경우 간결한 구조를 유지하기 위해 클라이언트에게 필요한 응답 3개로만 분리하여 사용하였습니다. (토큰이 존재하지 않음, 무효 토큰, 만료 토큰)

## Level.3

### 10. QueryDSL을 사용한 검색 기능 구현  
일정 조건 검색 기능 요구사항 추가에 따라 코드로 안전하게 동적쿼리를 구현하기 위해 QueryDSL을 사용하였습니다.  
또한, 로직에서 사용하지 않고 단순 조회 응답이므로 DTO 프로젝션을 통해 불필요한 엔티티 생성을 배제하고 DTO 변환 로직을 제거하여 코드를 간결하게 유지하였습니다.  
<br>
요청 DTO를 그대로 사용하고 DTO프로젝션 반환을 그대로 응답하여 API 스펙에 의존하긴 하지만,  
현재 요구사항에서 API 스펙이 변할 일이 빈번하지는 않다고 판단했고 레포지토리용 조건 DTO를 따로 분리하여 만드는 것이 현재로선 복잡도만 올라갈 것 같아 웹 계층 DTO를 그대로 사용하였습니다.  
<br>
카운트 쿼리의 경우, 매번 실행하지 않고 PageableExecutionUtils을 통해 첫 페이지만 존재하거나 마지막 페이지일 경우 불필요한 카운트 쿼리를 날리지 않고 전체 개수를 계산하도록 하였습니다.  
또한 현재로선 재사용할 부분은 없지만 각 조건을 메서드별로 깔끔하게 분리하기 위해 BooleanExpression을 사용하였습니다.  
<br>
created_at 컬럼 등 인덱스 추가로 조회 성능 최적화를 할 수 있는 부분이 존재합니다.


### 11. Transaction 심화

**Log 엔티티**  
로그는 다른 도메인과 비즈니스적 관계를 맺는 것이 아닌 기록용으로 남기는 것이므로  
N+1 문제 처리 등 불편함을 감수하면서까지 JPA 연관관계를 맺을 이유가 적다고 판단하였고 ID기반 방식을 선택하였습니다.
(userId, targetUserId, todoId)  

또한 로그로 인해 엔티티가 삭제되지 못하는 것을 예방하기 위해 FK 제약 조건 또한 설정하지 않았습니다.

로그는 해당 시점의 기록이고 변경될 일이 없는 데이터이기에 @Immutable로 하이버네이트 단에서 수정 쿼리를 발생하지 않도록 하였습니다.


**서비스 분리**  
Manager 비즈니스 로직과 로그 저장은 별개의 책임이라 서비스를 분리하였습니다. (ManagerService, ManagerLogService)  


**로그 저장 방식**  
로그 저장을 위한 3가지 방법 중 하나를 선택하였습니다.

1. ManagerService -> ManagerLogService 직접 호출  
   1. ManagerService 트랜잭션 내부이므로 프록시 커밋 단계에서 실패 시 실제 결과와 로그가 어긋날 수 있습니다. (로그가 성공이라 찍혔는데 롤백될 수 있는 경우)
   2. ManagerService가 비즈니스 로직과 무관한 로그 저장 위해 ManagerLogService에 의존하게 되어 응집도가 떨어집니다.

2문제 모두 트랜잭션 밖에서 처리하게 되면 해결되기에 크게 AOP, 파사드 2가지의 방법을 생각했습니다.  

2. AOP VS 파사드  
   1. 로그 저장은 비즈니스 흐름보다 부가 기능에 가까워 개념적으로는 AOP가 더 적합하다고 생각했습니다.  
   2. 다만, 현재 로그는 매니저 등록 한 곳에서만 사용되므로 여러 로직에 공통 처리를 적용하는 AOP의 장점이 크지 않을 뿐더러  
      AOP를 사용하게 되면 @Transactional과의 순서 조율, 매개변수 추출 등 초반 구조 설계가 다소 복잡해집니다.
   3. 이와 달리 파사드는 계층 구조 안에서 풀어내서 (매니저 등록->로그 저장)의 흐름이 한 눈에 보여 가독성이 좋습니다.  

따라서 현재 상황에서는 파사드를 선택하였습니다. 이후 로그가 필요한 로직이 늘어나면 AOP로 전환하게 됩니다.

**REQUIRES_NEW 설정**  
현재 파사드는 트랜잭션이 없고 이미 ManagerService, ManagerLogService의 트랜잭션이 분리되어 있습니다.  
다만, 요구사항 충족과 명시적으로 별개의 트랜잭션으로 처리해야한다는 점을 드러내기 위해 로그 저장 로직의 트랜잭션 전파 속성을 REQUIRES_NEW로 설정하였습니다.

**로그 저장 실패 처리**  
로그 저장이 실패할 경우 따로 파악하기 위해 예외 처리 후 콘솔에 로그를 찍었습니다.  
또한 로그 저장 실패 예외는 클라가 알 필요가 없으므로 로그만 찍고 따로 예외를 다시 던지진 않았습니다.

