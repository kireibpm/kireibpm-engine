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
package org.kireibpm.engine.search.form;

import java.util.List;

import org.kireibpm.engine.core.form.FormMappingService;
import org.kireibpm.engine.core.form.SFormMapping;
import org.kireibpm.engine.core.process.definition.ProcessDefinitionService;
import org.kireibpm.engine.form.FormMapping;
import org.kireibpm.engine.persistence.QueryOptions;
import org.kireibpm.engine.persistence.SBonitaReadException;
import org.kireibpm.engine.search.AbstractSearchEntity;
import org.kireibpm.engine.search.SearchOptions;
import org.kireibpm.engine.search.descriptor.SearchFormMappingDescriptor;
import org.kireibpm.engine.service.FormRequiredAnalyzer;
import org.kireibpm.engine.service.ModelConvertor;

/**
 * @author Baptiste Mesta
 */
public class SearchFormMappings extends AbstractSearchEntity<FormMapping, SFormMapping> {

    private final FormMappingService formMappingService;
    private final ProcessDefinitionService processDefinitionService;

    public SearchFormMappings(final FormMappingService formMappingService,
            final ProcessDefinitionService processDefinitionService,
            final SearchFormMappingDescriptor searchProfileDescriptor, final SearchOptions options) {
        super(searchProfileDescriptor, options);
        this.formMappingService = formMappingService;
        this.processDefinitionService = processDefinitionService;
    }

    @Override
    public long executeCount(final QueryOptions queryOptions) throws SBonitaReadException {
        return formMappingService.getNumberOfFormMappings(queryOptions);
    }

    @Override
    public List<SFormMapping> executeSearch(final QueryOptions queryOptions) throws SBonitaReadException {
        return formMappingService.searchFormMappings(queryOptions);
    }

    @Override
    public List<FormMapping> convertToClientObjects(final List<SFormMapping> serverObjects) {
        return ModelConvertor.toFormMappings(serverObjects, new FormRequiredAnalyzer(processDefinitionService));
    }

}
