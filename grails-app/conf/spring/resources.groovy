/*
    Copyright 2015 Australian National Botanic Gardens

    This file is part of NSL services project.

    Licensed under the Apache License, Version 2.0 (the "License"); you may not
    use this file except in compliance with the License. You may obtain a copy
    of the License at http://www.apache.org/licenses/LICENSE-2.0

    Unless required by applicable law or agreed to in writing, software
    distributed under the License is distributed on an "AS IS" BASIS,
    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
    See the License for the specific language governing permissions and
    limitations under the License.
*/

import au.org.biodiversity.nsl.ApiSessionStorageEvaluator
import org.apache.shiro.mgt.DefaultSubjectDAO
import au.org.biodiversity.nsl.RequestSequenceFilter
import org.springframework.boot.web.servlet.FilterRegistrationBean
import org.springframework.core.Ordered

import javax.servlet.DispatcherType

// Place your Spring DSL code here
beans = {
    shiroSessionStorageEvaluator(ApiSessionStorageEvaluator)

    shiroSubjectDAO(DefaultSubjectDAO) { bean ->
        sessionStorageEvaluator = ref("shiroSessionStorageEvaluator")
    }
    // 1. Define your custom filter as a Spring bean
    requestSequenceFilter(RequestSequenceFilter)

    // 2. Register it with Tomcat so it intercepts incoming requests
    requestSequenceFilterRegistration(FilterRegistrationBean) {
        filter = ref('requestSequenceFilter')
        urlPatterns = ['/*']  // Intercept every request
        order = -100           // Runs early in the filter chain (before security/controllers)
    }

    // The grails-shiro plugin registers its filter for REQUEST and ERROR dispatches only.
    // Spring Boot's ErrorPageFilter renders an error page with a FORWARD dispatch, so
    // without FORWARD the error page has no Shiro Subject and <shiro:*> tags in
    // layouts/main.gsp throw UnavailableSecurityManagerException.
    //
    // Register the filter once for all three dispatches. It must claim the servlet filter
    // name the plugin's own registration uses ("springShiroFilter"), otherwise the two
    // registrations collide and only one set of URL mappings survives (which drops Shiro
    // from normal requests). Setting the name explicitly makes that a single registration.
    shiroFilterRegistration(FilterRegistrationBean) {
        name = 'springShiroFilter'
        filter = ref('shiroFilter')
        urlPatterns = ['/*']
        dispatcherTypes = EnumSet.of(DispatcherType.REQUEST, DispatcherType.FORWARD, DispatcherType.ERROR)
        order = Ordered.HIGHEST_PRECEDENCE
    }
}
