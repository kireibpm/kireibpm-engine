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
package org.kireibpm.livingapps;

import org.kireibpm.engine.api.ApplicationAPI;
import org.kireibpm.engine.api.PageAPI;
import org.kireibpm.engine.api.ProfileAPI;
import org.kireibpm.engine.business.application.Application;
import org.kireibpm.engine.business.application.ApplicationSearchDescriptor;
import org.kireibpm.engine.exception.SearchException;
import org.kireibpm.engine.search.SearchOptionsBuilder;
import org.kireibpm.engine.search.SearchResult;
import org.kireibpm.livingapps.exception.CreationException;
import org.kireibpm.livingapps.menu.MenuFactory;

public class ApplicationModelFactory {

    private final ApplicationAPI applicationApi;
    private final PageAPI customPageApi;
    private final ProfileAPI profileApi;

    public ApplicationModelFactory(final ApplicationAPI applicationApi, final PageAPI customPageApi,
            final ProfileAPI profileApi) {
        this.applicationApi = applicationApi;
        this.customPageApi = customPageApi;
        this.profileApi = profileApi;
    }

    public ApplicationModel createApplicationModel(final String name) throws CreationException {

        try {
            final SearchResult<Application> result = applicationApi.searchApplications(
                    new SearchOptionsBuilder(0, 1)
                            .filter(ApplicationSearchDescriptor.TOKEN, name)
                            .done());

            if (result.getCount() == 0) {
                throw new CreationException("No application found with name " + name);
            }

            return new ApplicationModel(
                    applicationApi,
                    customPageApi,
                    profileApi,
                    result.getResult().get(0),
                    new MenuFactory(applicationApi));
        } catch (final SearchException e) {
            throw new CreationException("Error while searching for the application " + name, e);
        }
    }
}
