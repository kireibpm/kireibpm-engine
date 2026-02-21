/**
 * Copyright (C) 2019 Bonitasoft S.A.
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
package org.kireibpm.engine.search.process;

import java.util.List;

import org.kireibpm.engine.core.process.definition.ProcessDefinitionService;
import org.kireibpm.engine.core.process.instance.api.ProcessInstanceService;
import org.kireibpm.engine.core.process.instance.model.SProcessInstance;
import org.kireibpm.engine.persistence.QueryOptions;
import org.kireibpm.engine.persistence.SBonitaReadException;
import org.kireibpm.engine.search.AbstractProcessInstanceSearchEntity;
import org.kireibpm.engine.search.SearchOptions;
import org.kireibpm.engine.search.descriptor.SearchProcessInstanceDescriptor;

/**
 * @author Celine Souchet
 * @version 6.4.0
 * @since 6.4.0
 */
public class SearchFailedProcessInstances extends AbstractProcessInstanceSearchEntity {

    private final ProcessInstanceService processInstanceService;

    public SearchFailedProcessInstances(final ProcessInstanceService processInstanceService,
            final SearchProcessInstanceDescriptor searchEntitiesDescriptor,
            final SearchOptions options, final ProcessDefinitionService processDefinitionService) {
        super(searchEntitiesDescriptor, options, processDefinitionService);
        this.processInstanceService = processInstanceService;
    }

    @Override
    public long executeCount(final QueryOptions queryOptions) throws SBonitaReadException {
        return processInstanceService.getNumberOfFailedProcessInstances(queryOptions);
    }

    @Override
    public List<SProcessInstance> executeSearch(final QueryOptions queryOptions) throws SBonitaReadException {
        return processInstanceService.searchFailedProcessInstances(queryOptions);
    }

}
