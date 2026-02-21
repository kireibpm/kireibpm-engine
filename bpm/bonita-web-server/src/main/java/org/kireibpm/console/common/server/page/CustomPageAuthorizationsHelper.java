/**
 * Copyright (C) 2022 Bonitasoft S.A.
 * Bonitasoft, 32 rue Gustave Eiffel - 38000 Grenoble
 * This library is free software; you can redistribute it and/or modify it under the terms
 * of the GNU Lesser General Public License as published by the Free Software Foundation
 * version 2.1 of the License.
 * This library is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY;
 * without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 * You should have received a copy of the GNU Lesser General Public License along with this
 * program; if not, write to the Free Software Foundation, Inc., 51 Franklin Street, Fifth
 * Floor, Boston, MA 02110-1301, USA.
 **/
package org.kireibpm.console.common.server.page;

import org.kireibpm.engine.api.ApplicationAPI;
import org.kireibpm.engine.api.PageAPI;
import org.kireibpm.engine.business.application.Application;
import org.kireibpm.engine.business.application.ApplicationPageSearchDescriptor;
import org.kireibpm.engine.business.application.ApplicationSearchDescriptor;
import org.kireibpm.engine.exception.BonitaException;
import org.kireibpm.engine.search.SearchOptionsBuilder;
import org.kireibpm.engine.search.SearchResult;
import org.kireibpm.engine.session.APISession;
import org.kireibpm.livingapps.ApplicationModel;
import org.kireibpm.livingapps.ApplicationModelFactory;

/**
 * @author Julien Mege
 */
public class CustomPageAuthorizationsHelper {

    private final ApplicationAPI applicationAPI;
    private final PageAPI pageApi;
    private final APISession apiSession;
    private final ApplicationModelFactory applicationFactory;

    public CustomPageAuthorizationsHelper(final APISession apiSession, final ApplicationAPI applicationAPI,
            final PageAPI pageApi, final ApplicationModelFactory applicationModelFactory) {
        this.applicationAPI = applicationAPI;
        this.pageApi = pageApi;
        this.apiSession = apiSession;
        this.applicationFactory = applicationModelFactory;
    }

    public boolean isPageAuthorized(final String applicationToken, final String pageToken) {
        try {
            Long applicationId = getApplicationId(applicationToken);
            final ApplicationModel application = applicationFactory.createApplicationModel(applicationToken);

            if (applicationId == null || !application.authorize(apiSession)) {
                return false;
            }

            return applicationAPI.searchApplicationPages(new SearchOptionsBuilder(0, 0)
                    .filter(ApplicationPageSearchDescriptor.APPLICATION_ID, applicationId)
                    .filter(ApplicationPageSearchDescriptor.PAGE_ID, pageApi.getPageByName(pageToken).getId())
                    .done()).getCount() > 0;
        } catch (final Exception e) {
            return false;
        }
    }

    private Long getApplicationId(String applicationToken) throws BonitaException {
        SearchResult<Application> applicationSResult = applicationAPI.searchApplications(new SearchOptionsBuilder(0, 1)
                .filter(ApplicationSearchDescriptor.TOKEN, applicationToken).done());

        if (applicationSResult.getResult().isEmpty()) {
            return null;
        }

        return applicationSResult.getResult().get(0).getId();
    }

}
