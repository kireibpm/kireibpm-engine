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
package org.kireibpm.web.rest.server.datastore.page;

import org.kireibpm.console.common.server.page.CustomPageService;
import org.kireibpm.console.common.server.preferences.constants.WebBonitaConstantsUtils;
import org.kireibpm.console.common.server.utils.BonitaHomeFolderAccessor;
import org.kireibpm.engine.api.PageAPI;
import org.kireibpm.engine.session.APISession;

public class PageDatastoreFactory {

    public PageDatastore create(final APISession engineSession, final WebBonitaConstantsUtils constantsValue,
            final PageAPI pageAPI) {
        return new PageDatastore(engineSession,
                constantsValue,
                pageAPI,
                new CustomPageService(),
                new BonitaHomeFolderAccessor());
    }
}
