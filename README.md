# Spring Praktika — Bean Scope-ları və Dependency Injection

İşə salma:
```bash
./gradlew bootRun
```

Testlər və build:
```bash
./gradlew test bootJar
```

## Endpoint-lər

- `POST /api/v1/user-info/create`
- `GET /api/v1/user-info/{id}`
- `GET /api/v1/user-info/all`
- `GET /api/v1/user-info/recent`
- `GET /api/v1/scope-demo`
- `GET /api/v1/stats`

## Cavablar

### Tapşırıq 6
10 sorğu göndərdikdə konstruktor logu (`... yaradildi`) yalnız **1 dəfə** çıxır, çünki controller, service və repository default olaraq singleton scope-dadır və `this.hashCode()` eyni qalır.

### Tapşırıq 8
Adi `HashMap` və `long` sayac thread-safe deyil. Singleton bean-i eyni anda bir neçə HTTP sorğusu (bir neçə thread) paylaşdığı üçün paralel `put` zamanı data itə və ya `id` dəyərləri təkrarlana bilər. Buna görə `ConcurrentHashMap` və `AtomicLong` istifadə olunub.

### Tapşırıq 11
`UserAuditLog` birbaşa singleton `UserInfoService` konstruktoruna inject olunsaydı, yalnız 1 dəfə yaradılardı və 3 user yaradanda eyni **1** `auditId` görünərdi. `ObjectProvider<UserAuditLog>.getObject()` ilə hər çağırışda yeni instance alınır.

### Tapşırıq 13
Tətbiq bağlananda `UserAuditLog`-un `@PreDestroy` logu çıxmır. Spring prototype bean-ləri yaradıb istifadəçiyə təhvil verir, sonrakı lifecycle və destroy mərhələsini izləmir.

### Tapşırıq 18
`@Scope("request")` proxyMode olmadan yazıldıqda tətbiq açılmır və `ScopeNotActiveException` / bean creation xətası verir, çünki singleton bean yaradılan anda aktiv HTTP sorğusu yoxdur. `@RequestScope` daxildə `proxyMode = ScopedProxyMode.TARGET_CLASS` təyin edərək bu problemi həll edir.

### Tapşırıq 19
`requestContext.getClass()` nəticəsi `RequestContext$$SpringCGLIB$$...` kimi CGLIB proxy sinfini göstərir. Singleton-a əsl request obyekti yox, bu proxy inject olunur; metod çağırılanda proxy həmin thread-ə aid cari HTTP sorğusunun obyektinə yönləndirir.

### Tapşırıq 24
Chrome-da `/1`, `/3`, `/2`, `/1` açdıqdan sonra `/recent` nəticəsi `[1, 2, 3]` qaytarır. Incognito pəncərəsində ayrı session olduğu üçün (`JSESSIONID` fərqlidir) `/recent` boş gəlir. Postman-da cookie göndərilməzsə və ya saxlanmazsa, hər sorğu yeni session yaradır və siyahı boş qala bilər.

### Tapşırıq 25
Siyahını request scope-da saxlasaydıq, hər HTTP sorğusu bitəndə məlumat silinərdi və `/recent` həmişə boş qayıdardı.

### Tapşırıq 27
Həm `InMemoryUserRepository`, həm `MockUserRepository` aktiv olanda Spring hansını inject edəcəyini bilmir və `NoUniqueBeanDefinitionException` atır.

### Tapşırıq 28–29
Birinci üsul default bean-ə `@Primary` qoymaqdır. İkinci üsul isə konkret bean-i `@Qualifier("mockUserRepository")` ilə seçməkdir. `@Primary` və `@Qualifier` birlikdə olarsa `@Qualifier` üstünlük qazanır.

### Tapşırıq 32
`UserInfoServiceTest` Spring context olmadan `Mockito.mock(...)` və `new UserInfoService(...)` ilə işləyir. Field injection (`@Autowired` sahə üzərində) istifadə olunsaydı, konstruktor parametrləri olmadığı üçün unit testdə mock-ları ötürmək olmazdı və `NullPointerException` yaranardı.

### Tapşırıq 33
Hər iki repository aktiv olanda `List<UserRepository>` siyahısına 2 element gəlir; `@ConditionalOnProperty` ilə biri aktiv olanda 1 element gəlir.

### Tapşırıq 34
| Çağırış | `singletonHashCode` | `firstPrototypeAuditId` | `secondPrototypeAuditId` | `requestId` |
|---|---|---|---|---|
| 1 | Eyni | Fərqli (UUID-1) | Fərqli (UUID-2) | Fərqli (R1) |
| 2 | Eyni | Fərqli (UUID-3) | Fərqli (UUID-4) | Fərqli (R2) |
| 3 | Eyni | Fərqli (UUID-5) | Fərqli (UUID-6) | Fərqli (R3) |

### Tapşırıq 36
`application.yml`-də `app.repository-type: memory` və ya `mock` dəyərinə görə `@ConditionalOnProperty` yalnız uyğun repository bean-ini kontekstə əlavə edir.

### Tapşırıq 37
`AppBeanPostProcessor` yalnız `az.iktex` paketi ilə başlayan bean-lər üçün `postProcessBeforeInitialization` və `postProcessAfterInitialization` addımlarını loglayır: əvvəl konstruktor işləyir, sonra `BPP BEFORE`, `@PostConstruct`, sonda `BPP AFTER`.
