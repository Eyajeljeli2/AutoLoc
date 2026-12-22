# Atelier 10 : Programmation Orientée Aspect (Spring AOP)

Ce document récapitule l'implémentation complète de la **Programmation Orientée Aspect (AOP)** sur la couche Service du projet **AutoLoc**.

---

## 1. Dépendance Maven (`pom.xml`)

Sous Spring Boot `4.1.1`, la prise en charge AspectJ / Spring AOP est activée via le starter officiel dans [`pom.xml`](file:///c:/Users/DELL/Downloads/autoloc-api/pom.xml) :

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-aspectj</artifactId>
</dependency>
```

---

## 2. Classes de configuration et d'aspects ajoutées

### A. Classe de configuration : [`AopConfig`](file:///c:/Users/DELL/Downloads/autoloc-api/src/main/java/tn/esprit/autoloc/config/AopConfig.java)
Active la génération automatique des proxies AspectJ (`@EnableAspectJAutoProxy`).

```java
package tn.esprit.autoloc.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@Configuration
@EnableAspectJAutoProxy
public class AopConfig {
}
```

### B. Aspect de journalisation : [`LoggingAspect`](file:///c:/Users/DELL/Downloads/autoloc-api/src/main/java/tn/esprit/autoloc/aspect/LoggingAspect.java)
Cible toutes les méthodes de la couche service via le pointcut :
`execution(* tn.esprit.autoloc.service.*.*(..))`

* **`@Before`** : journalise l'entrée dans la méthode service, son nom et ses arguments.
* **`@After`** : journalise la sortie de la méthode (bloc `finally`, exécuté dans tous les cas).
* **`@AfterReturning`** : journalise le succès et un résumé de la valeur retournée.
* **`@AfterThrowing`** : journalise le type et le message d'erreur lorsqu'une exception métier ou technique est levée.

### C. Aspect de performance : [`PerformanceAspect`](file:///c:/Users/DELL/Downloads/autoloc-api/src/main/java/tn/esprit/autoloc/aspect/PerformanceAspect.java)
* **`@Around`** (`ProceedingJoinPoint`) : mesure et affiche le temps d'exécution exact (en `ms`) de chaque méthode de la couche service.

---

## 3. Extrait réel d'affichage au niveau des logs

### Cas nominal (`AgenceServiceImpl.findAll()`) :
```text
INFO  tn.esprit.autoloc.aspect.LoggingAspect   : [AOP @Before] Entrée dans AgenceServiceImpl.findAll() | Arguments : []
INFO  t.e.autoloc.aspect.PerformanceAspect     : [AOP @Around] Démarrage chronomètre pour AgenceServiceImpl.findAll()
INFO  t.e.autoloc.aspect.PerformanceAspect     : [AOP @Around] Temps d'exécution de AgenceServiceImpl.findAll() : 308 ms
INFO  tn.esprit.autoloc.aspect.LoggingAspect   : [AOP @AfterReturning] Succès de AgenceServiceImpl.findAll() | Retour : ListN(taille=2)
INFO  tn.esprit.autoloc.aspect.LoggingAspect   : [AOP @After] Fin d'exécution de AgenceServiceImpl.findAll()
```

### Cas d'exception (`AgenceServiceImpl.findById(999999L)`) :
```text
INFO  tn.esprit.autoloc.aspect.LoggingAspect   : [AOP @Before] Entrée dans AgenceServiceImpl.findById() | Arguments : [999999]
INFO  t.e.autoloc.aspect.PerformanceAspect     : [AOP @Around] Démarrage chronomètre pour AgenceServiceImpl.findById()
INFO  t.e.autoloc.aspect.PerformanceAspect     : [AOP @Around] Temps d'exécution de AgenceServiceImpl.findById() : 37 ms
ERROR tn.esprit.autoloc.aspect.LoggingAspect   : [AOP @AfterThrowing] Exception dans AgenceServiceImpl.findById() | Type : ResourceNotFoundException | Message : Agence introuvable avec l'identifiant 999999
INFO  tn.esprit.autoloc.aspect.LoggingAspect   : [AOP @After] Fin d'exécution de AgenceServiceImpl.findById()
```

---

## 4. Tests automatisés

La classe [`AopAspectTest`](file:///c:/Users/DELL/Downloads/autoloc-api/src/test/java/tn/esprit/autoloc/aspect/AopAspectTest.java) vérifie à l'aide de `CapturedOutput` l'exécution effective de l'ensemble des advices (`@Before`, `@Around`, `@AfterReturning`, `@After`, `@AfterThrowing`).

Exécution complète :
```text
[INFO] Tests run: 31, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```
