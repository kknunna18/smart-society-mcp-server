package com.example.smartsocietymcp.tools;

import org.junit.jupiter.api.Test;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;

class ResidentRegistrationToolContractTest {
 @Test void exposesPrepareAndConfirmToolMethods() throws Exception {
  Method prepare=SocietyMcpTools.class.getMethod("prepareResidentRegistration",String.class,String.class,String.class,String.class,String.class);
  Method confirm=SocietyMcpTools.class.getMethod("confirmResidentRegistration",String.class);
  assertNotNull(prepare);
  assertNotNull(confirm);
 }
}