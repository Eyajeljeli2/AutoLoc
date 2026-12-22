package tn.esprit.autoloc.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * Configuration globale de la Programmation Orientée Aspect (AOP).
 * Active la génération automatique de proxies AspectJ pour intercepter les beans Spring
 * (notamment les services de la couche métier).
 */
@Configuration
@EnableAspectJAutoProxy
public class AopConfig {
}
