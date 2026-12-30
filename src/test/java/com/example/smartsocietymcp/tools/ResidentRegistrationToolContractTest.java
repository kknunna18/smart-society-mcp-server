package com.example.smartsocietymcp.tools;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class ResidentRegistrationToolContractTest {

    @Test
    void exposesSocietyScopedPrepareAndConfirmToolMethods() throws Exception {
        Method prepare = SocietyMcpTools.class.getMethod(
                "prepareResidentRegistration",
                Long.class, String.class, String.class, String.class, String.class, String.class);
        Method confirm = SocietyMcpTools.class.getMethod("confirmResidentRegistration", String.class);

        assertNotNull(prepare);
        assertNotNull(confirm);
    }
}
