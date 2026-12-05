package com.pup.taguig.controller;

import org.springframework.aot.generate.Generated;
import org.springframework.beans.factory.aot.AutowiredFieldValueResolver;
import org.springframework.beans.factory.support.RegisteredBean;

/**
 * Autowiring for {@link EquipmentController}.
 */
@Generated
public class EquipmentController__Autowiring {
  /**
   * Apply the autowiring.
   */
  public static EquipmentController apply(RegisteredBean registeredBean,
      EquipmentController instance) {
    AutowiredFieldValueResolver.forRequiredField("equipmentService").resolveAndSet(registeredBean, instance);
    return instance;
  }
}
