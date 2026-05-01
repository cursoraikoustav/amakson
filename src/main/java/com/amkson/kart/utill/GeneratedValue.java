package com.amkson.kart.utill;


import com.amkson.kart.enums.GenerationType;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface GeneratedValue {
  GenerationType generationType() default GenerationType.DEFAULT;
}

