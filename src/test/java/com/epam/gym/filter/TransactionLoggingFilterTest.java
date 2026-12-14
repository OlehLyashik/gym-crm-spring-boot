package com.epam.gym.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

class TransactionLoggingFilterTest {

    private final TransactionLoggingFilter filter = new TransactionLoggingFilter();

    @Test
    void doFilter_shouldReuseIncomingTransactionIdAndKeepBody() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api");
        request.addHeader(TransactionLoggingFilter.TRANSACTION_ID_HEADER, "tx-1");
        request.setContent("{\"password\":\"secret\"}".getBytes());
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = (req, res) -> {
            req.getInputStream().readAllBytes();
            assertEquals("tx-1", MDC.get(TransactionLoggingFilter.MDC_KEY));
            ((HttpServletResponse) res).getWriter().write("ok");
        };

        filter.doFilter(request, response, chain);

        assertEquals("tx-1", response.getHeader(TransactionLoggingFilter.TRANSACTION_ID_HEADER));
        assertEquals("ok", response.getContentAsString());
        assertNull(MDC.get(TransactionLoggingFilter.MDC_KEY));
    }

    @Test
    void doFilter_shouldGenerateTransactionIdWhenMissing() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(new MockHttpServletRequest("GET", "/api"), response, (req, res) -> { });

        assertNotNull(response.getHeader(TransactionLoggingFilter.TRANSACTION_ID_HEADER));
    }

    @Test
    void maskSensitiveData_shouldHidePasswords() {
        String masked = TransactionLoggingFilter.maskSensitiveData(
                "{\"oldPassword\":\"one\",\"newPassword\":\"two\"}");

        assertEquals("{\"oldPassword\":\"***\",\"newPassword\":\"***\"}", masked);
        assertEquals("", TransactionLoggingFilter.maskSensitiveData(null));
    }
}
