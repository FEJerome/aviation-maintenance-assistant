package cn.pandazi.aviation_maintenance_assistant.config;

import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThatCode;

class RateLimitPropertiesTest {

    @Test
    void turkishLocaleStillParsesMinuteRefillPeriods() {
        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr"));
            RateLimitProperties properties = new RateLimitProperties();
            properties.setRefillPeriod("30m");

            assertThatCode(properties::validate).doesNotThrowAnyException();
        } finally {
            Locale.setDefault(previous);
        }
    }
}
