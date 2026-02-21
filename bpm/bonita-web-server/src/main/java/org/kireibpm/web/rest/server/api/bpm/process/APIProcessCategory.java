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
package org.kireibpm.web.rest.server.api.bpm.process;

import org.kireibpm.web.rest.model.bpm.process.ProcessCategoryDefinition;
import org.kireibpm.web.rest.model.bpm.process.ProcessCategoryItem;
import org.kireibpm.web.rest.server.api.ConsoleAPI;
import org.kireibpm.web.rest.server.datastore.bpm.process.ProcessCategoryDatastore;
import org.kireibpm.web.rest.server.framework.api.APIHasAdd;
import org.kireibpm.web.rest.server.framework.api.APIHasDelete;
import org.kireibpm.web.rest.server.framework.api.Datastore;
import org.kireibpm.web.toolkit.client.data.item.ItemDefinition;

/**
 * @author Séverin Moussel
 */
public class APIProcessCategory extends ConsoleAPI<ProcessCategoryItem> implements
        APIHasAdd<ProcessCategoryItem>,
        APIHasDelete {

    @Override
    protected ItemDefinition defineItemDefinition() {
        return ProcessCategoryDefinition.get();
    }

    @Override
    protected Datastore defineDefaultDatastore() {
        return new ProcessCategoryDatastore(getEngineSession());
    }

}
