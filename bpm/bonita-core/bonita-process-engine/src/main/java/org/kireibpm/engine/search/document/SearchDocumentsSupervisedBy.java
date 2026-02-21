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
package org.kireibpm.engine.search.document;

import java.util.List;

import org.kireibpm.engine.core.document.api.DocumentService;
import org.kireibpm.engine.core.document.model.SMappedDocument;
import org.kireibpm.engine.persistence.QueryOptions;
import org.kireibpm.engine.persistence.SBonitaReadException;
import org.kireibpm.engine.search.AbstractDocumentSearchEntity;
import org.kireibpm.engine.search.SearchOptions;
import org.kireibpm.engine.search.descriptor.SearchDocumentDescriptor;

/**
 * @author Zhang Bole
 */
public class SearchDocumentsSupervisedBy extends AbstractDocumentSearchEntity {

    private final DocumentService documentService;

    private final long userId;

    public SearchDocumentsSupervisedBy(final DocumentService documentService,
            final SearchDocumentDescriptor searchDescriptor,
            final SearchOptions options, final long userId) {
        super(searchDescriptor, options, documentService);
        this.documentService = documentService;
        this.userId = userId;
    }

    @Override
    public long executeCount(final QueryOptions searchOptions) throws SBonitaReadException {
        return documentService.getNumberOfDocumentsSupervisedBy(userId, searchOptions);
    }

    @Override
    public List<SMappedDocument> executeSearch(final QueryOptions searchOptions) throws SBonitaReadException {
        return documentService.searchDocumentsSupervisedBy(userId, searchOptions);
    }

}
