package com.example.lms.destination.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "lms.destination")
public class DestinationServiceProperties {

        private String destinationServiceUri;
        private String tokenServiceUri;
        private String clientId;
        private String clientSecret;

        public String getDestinationServiceUri() {
                return destinationServiceUri;
        }

        public void setDestinationServiceUri(String destinationServiceUri) {
                this.destinationServiceUri = destinationServiceUri;
        }

        public String getTokenServiceUri() {
                return tokenServiceUri;
        }

        public void setTokenServiceUri(String tokenServiceUri) {
                this.tokenServiceUri = tokenServiceUri;
        }

        public String getClientId() {
                return clientId;
        }

        public void setClientId(String clientId) {
                this.clientId = clientId;
        }

        public String getClientSecret() {
                return clientSecret;
        }

        public void setClientSecret(String clientSecret) {
                this.clientSecret = clientSecret;
        }
}