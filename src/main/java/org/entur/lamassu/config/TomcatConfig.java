/*
 *
 *
 *  * Licensed under the EUPL, Version 1.2 or – as soon they will be approved by
 *  * the European Commission - subsequent versions of the EUPL (the "Licence");
 *  * You may not use this work except in compliance with the Licence.
 *  * You may obtain a copy of the Licence at:
 *  *
 *  *   https://joinup.ec.europa.eu/software/page/eupl
 *  *
 *  * Unless required by applicable law or agreed to in writing, software
 *  * distributed under the Licence is distributed on an "AS IS" basis,
 *  * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  * See the Licence for the specific language governing permissions and
 *  * limitations under the Licence.
 *
 */

package org.entur.lamassu.config;

import org.springframework.boot.tomcat.ConfigurableTomcatWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

@Configuration
public class TomcatConfig
  implements WebServerFactoryCustomizer<ConfigurableTomcatWebServerFactory>, Ordered {

  /**
   * Tomcat 11.0.27 rejects requests with more than 10 Accept-Language locales, and Spring
   * reads the locale on every request, so those clients got a 500. The header size limit
   * still bounds the parsing.
   *
   * Spring Boot 4.1.3 sets server.tomcat.max-locale-count (default 10) in a customizer that
   * runs after TomcatConnectorCustomizer beans, so this has to run after Boot's customizer.
   * A property would not work in production, where spring.config.location replaces the
   * bundled application.properties.
   */
  @Override
  public void customize(ConfigurableTomcatWebServerFactory factory) {
    factory.addConnectorCustomizers(connector -> connector.setMaxLocaleCount(100));
  }

  @Override
  public int getOrder() {
    return Ordered.LOWEST_PRECEDENCE;
  }
}
