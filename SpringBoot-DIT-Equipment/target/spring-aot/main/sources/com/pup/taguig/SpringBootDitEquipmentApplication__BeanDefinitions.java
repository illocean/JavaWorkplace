package com.pup.taguig;

import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.RootBeanDefinition;

/**
 * Bean definitions for {@link SpringBootDitEquipmentApplication}.
 */
@Generated
public class SpringBootDitEquipmentApplication__BeanDefinitions {
  /**
   * Get the bean definition for 'springBootDitEquipmentApplication'.
   */
  public static BeanDefinition getSpringBootDitEquipmentApplicationBeanDefinition() {
    RootBeanDefinition beanDefinition = new RootBeanDefinition(SpringBootDitEquipmentApplication.class);
    beanDefinition.setInstanceSupplier(SpringBootDitEquipmentApplication::new);
    return beanDefinition;
  }
}
