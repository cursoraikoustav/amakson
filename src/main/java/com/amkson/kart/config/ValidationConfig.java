package com.amkson.kart.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.validation.beanvalidation.MethodValidationPostProcessor;
import org.springframework.web.reactive.config.WebFluxConfigurer;

/**
 * Validation configuration for the Kart application.
 * Ensures that Jakarta Bean Validation is properly configured for both
 * traditional MVC controllers and reactive WebFlux controllers.
 */
@Configuration
public class ValidationConfig implements WebFluxConfigurer {

  /**
   * Creates a LocalValidatorFactoryBean for Jakarta Bean Validation.
   * This bean provides the Validator instance used for validation.
   *
   * @return LocalValidatorFactoryBean configured for Jakarta Validation
   */
  @Bean
  public LocalValidatorFactoryBean validator() {
    LocalValidatorFactoryBean validatorFactoryBean = new LocalValidatorFactoryBean();
    // Configure validator factory if needed
    return validatorFactoryBean;
  }

  /**
   * Creates a MethodValidationPostProcessor for method-level validation.
   * This enables validation of method parameters and return values
   * annotated with validation constraints.
   *
   * @return MethodValidationPostProcessor for method validation
   */
  @Bean
  public MethodValidationPostProcessor methodValidationPostProcessor() {
    MethodValidationPostProcessor processor = new MethodValidationPostProcessor();
    processor.setValidator(validator());
    return processor;
  }

}
