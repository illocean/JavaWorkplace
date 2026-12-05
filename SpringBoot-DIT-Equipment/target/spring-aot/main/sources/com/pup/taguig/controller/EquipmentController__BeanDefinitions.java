package com.pup.taguig.controller;

import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.InstanceSupplier;
import org.springframework.beans.factory.support.RootBeanDefinition;

/**
 * Bean definitions for {@link EquipmentController}.
 */
@Generated
public class EquipmentController__BeanDefinitions {
  /**
   * Get the bean definition for 'equipmentController'.
   */
  public static BeanDefinition getEquipmentControllerBeanDefinition() {
    RootBeanDefinition beanDefinition = new RootBeanDefinition(EquipmentController.class);
    InstanceSupplier<EquipmentController> instanceSupplier = InstanceSupplier.using(EquipmentController::new);
    instanceSupplier = instanceSupplier.andThen(EquipmentController__Autowiring::apply);
    beanDefinition.setInstanceSupplier(instanceSupplier);
    return beanDefinition;
  }
}
