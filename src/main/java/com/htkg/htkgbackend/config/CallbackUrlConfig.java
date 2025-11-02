package com.htkg.htkgbackend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "callbackurlconfig")
public class CallbackUrlConfig {
    private String callbackUrl;

   public String getCallbackUrl() {
      return callbackUrl;
   }

   public void setCallbackUrl(String callbackUrl) {
      this.callbackUrl = callbackUrl;
   }
}
