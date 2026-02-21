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

import static org.kireibpm.web.rest.model.bpm.process.ProcessConnectorItem.ATTRIBUTE_PROCESS_ID;

import java.util.List;
import java.util.Map;

import org.kireibpm.engine.bpm.connector.ConnectorCriterion;
import org.kireibpm.web.rest.model.bpm.process.ProcessConnectorDefinition;
import org.kireibpm.web.rest.model.bpm.process.ProcessConnectorItem;
import org.kireibpm.web.rest.server.api.ConsoleAPI;
import org.kireibpm.web.rest.server.datastore.bpm.process.ProcessConnectorDatastore;
import org.kireibpm.web.rest.server.datastore.bpm.process.ProcessDatastore;
import org.kireibpm.web.rest.server.framework.api.APIHasGet;
import org.kireibpm.web.rest.server.framework.api.APIHasSearch;
import org.kireibpm.web.rest.server.framework.api.Datastore;
import org.kireibpm.web.rest.server.framework.exception.APIFilterMandatoryException;
import org.kireibpm.web.rest.server.framework.search.ItemSearchResult;
import org.kireibpm.web.toolkit.client.common.util.MapUtil;
import org.kireibpm.web.toolkit.client.data.item.ItemDefinition;

/**
 * @author Séverin Moussel
 */
public class APIProcessConnector extends ConsoleAPI<ProcessConnectorItem> implements
        APIHasGet<ProcessConnectorItem>,
        APIHasSearch<ProcessConnectorItem> {

    @Override
    protected ItemDefinition defineItemDefinition() {
        return ProcessConnectorDefinition.get();
    }

    @Override
    protected Datastore defineDefaultDatastore() {
        return new ProcessConnectorDatastore(getEngineSession());
    }

    @Override
    public String defineDefaultSearchOrder() {
        return ConnectorCriterion.DEFINITION_ID_ASC.name();
    }

    @Override
    public ItemSearchResult<ProcessConnectorItem> search(final int page, final int resultsByPage, final String search,
            final String orders,
            final Map<String, String> filters) {

        if (MapUtil.isBlank(filters, ATTRIBUTE_PROCESS_ID)) {
            throw new APIFilterMandatoryException(ATTRIBUTE_PROCESS_ID);
        }

        return super.search(page, resultsByPage, search, orders, filters);
    }

    @Override
    protected void fillDeploys(final ProcessConnectorItem item, final List<String> deploys) {

        if (isDeployable(ATTRIBUTE_PROCESS_ID, deploys, item)) {
            item.setDeploy(ATTRIBUTE_PROCESS_ID,
                    new ProcessDatastore(getEngineSession()).get(item.getProcessId()));
        }
    }
}
