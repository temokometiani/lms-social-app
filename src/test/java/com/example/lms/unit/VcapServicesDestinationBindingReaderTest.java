package com.example.lms.unit;

import com.example.lms.btp.smtp.destination.VcapServicesDestinationBindingReader;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VcapServicesDestinationBindingReaderTest {

    @Test
    void readsCredentialsFromVcapServices() {
        String vcap = """
            {
              "destination": [{
                "credentials": {
                  "uri": "https://destination.example.com",
                  "url": "https://xsuaa.example.com",
                  "clientid": "cid",
                  "clientsecret": "csecret"
                }
              }]
            }
        """;

        var reader = new VcapServicesDestinationBindingReader(new ObjectMapper(), () -> vcap);
        var creds = reader.read();

        assertEquals("cid", creds.clientid());
        assertEquals("csecret", creds.clientsecret());
        assertEquals("https://destination.example.com", creds.destinationUri().toString());
        assertEquals("https://xsuaa.example.com", creds.tokenUri().toString());
    }

    @Test
    void throws_whenVcapMissing() {
        var reader = new VcapServicesDestinationBindingReader(new ObjectMapper(), () -> "");
        assertThrows(IllegalStateException.class, reader::read);
    }

    @Test
    void throws_whenDestinationBindingMissing() {
        String vcap = """
            { "feature-flags": [] }
        """;
        var reader = new VcapServicesDestinationBindingReader(new ObjectMapper(), () -> vcap);
        assertThrows(IllegalStateException.class, reader::read);
    }
}
