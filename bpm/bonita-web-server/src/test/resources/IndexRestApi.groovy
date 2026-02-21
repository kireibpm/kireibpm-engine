package org.kireibpm.test.page

import javax.servlet.http.HttpServletRequest

import org.kireibpm.web.extension.rest.RestAPIContext
import org.kireibpm.web.extension.rest.RestApiController
import org.kireibpm.web.extension.rest.RestApiResponse
import org.kireibpm.web.extension.rest.RestApiResponseBuilder

class IndexRestApi implements RestApiController {

    @Override
    RestApiResponse doHandle(HttpServletRequest request, RestApiResponseBuilder responseBuilder, RestAPIContext context) {
        return responseBuilder.withResponse("result").build()
    }

}
