# ⚠️ PROBLÈME CRITIQUE - API Gateway NE ROUTE PAS

## Symptômes
- ✅ Tous les services backend fonctionnent (8081-8085)
- ✅ Tous les services sont enregistrés dans Eureka
- ✅ Gateway démarre sans erreur (port 8080)
- ❌ **Gateway retourne 404 sur TOUTES les routes** (`/api/v1/events`, `/api/v1/auth/login`)
- ❌ Frontend ne peut pas se connecter à l'API

## Tests Effectués

### Test 1: Service Event direct (8082)
```bash
curl http://localhost:8082/api/v1/events
```
✅ **SUCCÈS** : 34 événements retournés

### Test 2: Gateway vers Events (8080)
```bash
curl http://localhost:8080/api/v1/events
```
❌ **404 Not Found**

### Test 3: Gateway Health
```bash
curl http://localhost:8080/actuator/health
```
✅ **{"status":"UP"}**

## Configurations Testées

### 1. URIs avec LoadBalancer (lb://)
```yaml
uri: lb://event-service  # NE FONCTIONNE PAS
uri: lb://EVENT-SERVICE  # NE FONCTIONNE PAS
```

### 2. URIs directs
```yaml
uri: http://localhost:8082  # NE FONCTIONNE PAS
```

### 3. Avec/sans Config Server
- Config local (`application.yml`) : NE FONCTIONNE PAS
- Config distant (Config Server) : NE FONCTIONNE PAS

## Hypothèses

### 1. Problème de dépendance Gateway
- Artifact : `spring-cloud-starter-gateway-server-webflux`
- Spring Boot : 4.0.8
- Spring Cloud : 2025.1.2
- **Peut-être incompatibilité ou mauvaise config**

### 2. Routes non chargées
- L'endpoint `/actuator/gateway/routes` retourne 404
- Les routes définies dans `application.yml` ne sont PAS appliquées

### 3. Problème WebFlux
- Gateway utilise WebFlux (réactif)
- Peut-être conflit avec Eureka Client ou LoadBalancer

## 🚨 SOLUTIONS POSSIBLES

### Solution 1: Contourner le Gateway (TEMPORAIRE - DEMO)
**Pour la demo de demain**, modifier le frontend pour appeler **directement** les services :

#### Dans `environment.ts` :
```typescript
export const environment = {
  production: false,
  // apiUrl: 'http://localhost:8080/api/v1',  // ❌ Gateway ne marche pas
  authUrl: 'http://localhost:8081/api/v1',     // ✅ Direct Customer Service
  eventUrl: 'http://localhost:8082/api/v1',    // ✅ Direct Event Service
  bookingUrl: 'http://localhost:8083/api/v1',  // ✅ Direct Booking Service
  paymentUrl: 'http://localhost:8084/api/v1',  // ✅ Direct Payment Service
  ticketUrl: 'http://localhost:8085/api/v1'    // ✅ Direct Ticket Service
};
```

**AVANTAGE** : Fonctionne immédiatement pour la demo
**INCONVÉNIENT** : Pas de point d'entrée unique, pas de load balancing

### Solution 2: Recréer le Gateway from scratch
Supprimer complètement `api-gateway` et recréer avec Spring Initializr :
- Spring Boot 3.3.x (plus stable que 4.0.8)
- Spring Cloud 2023.x
- Dependencies: Gateway, Eureka Client, Config Client, Actuator

### Solution 3: Utiliser nginx comme reverse proxy
Installer nginx et configurer le routing :
```nginx
location /api/v1/auth {
    proxy_pass http://localhost:8081/api/v1/auth;
}
location /api/v1/events {
    proxy_pass http://localhost:8082/api/v1/events;
}
...
```

### Solution 4: Ajouter @EnableDiscoveryClient explicitement
Dans `ApiGatewayApplication.java` :
```java
@SpringBootApplication
@EnableDiscoveryClient  // ← AJOUTER
public class ApiGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
```

### Solution 5: Configuration Java (RouteLocator)
Remplacer YAML par configuration Java :
```java
@Bean
public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
    return builder.routes()
        .route("event-service", r -> r
            .path("/api/v1/events/**")
            .uri("http://localhost:8082"))
        .build();
}
```

## 🎯 RECOMMANDATION URGENTE

**Pour la demo de DEMAIN** :

1. **IMMEDIAT** : Modifier le frontend pour appeler directement les services (Solution 1)
2. **APRÈS LA DEMO** : Recréer le Gateway avec Spring Boot 3.3.x (Solution 2)

## Fichiers Modifiés

- `services/api-gateway/src/main/resources/application.yml` (10+ modifications)
- `services/api-gateway/pom.xml` (ajout LoadBalancer)
- `services/config-server/src/main/resources/config/api-gateway.yml` (minuscules lb://)

## État Actuel

- Gateway UP mais ne route rien
- Services tous fonctionnels
- Frontend bloqué par 404
- **Demo compromise si Gateway pas réglé**

---

**Créé le** : 2026-12-24 11:46 UTC  
**Priorité** : 🔴 CRITIQUE - DEMO DEMAIN
