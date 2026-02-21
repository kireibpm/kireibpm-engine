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
package org.kireibpm.engine.search.events.trigger;

import java.util.List;

import org.kireibpm.engine.bpm.flownode.WaitingEvent;
import org.kireibpm.engine.core.process.instance.api.event.EventInstanceService;
import org.kireibpm.engine.core.process.instance.model.event.handling.SWaitingEvent;
import org.kireibpm.engine.persistence.QueryOptions;
import org.kireibpm.engine.persistence.SBonitaReadException;
import org.kireibpm.engine.search.AbstractSearchEntity;
import org.kireibpm.engine.search.SearchOptions;
import org.kireibpm.engine.search.descriptor.SearchEntityDescriptor;
import org.kireibpm.engine.service.ModelConvertor;

/**
 * @author Elias Ricken de Medeiros
 * @author Matthieu Chaffotte
 */
public class SearchWaitingEvents extends AbstractSearchEntity<WaitingEvent, SWaitingEvent> {

    private final EventInstanceService eventInstanceService;

    public SearchWaitingEvents(final SearchEntityDescriptor searchDescriptor, final SearchOptions options,
            final EventInstanceService eventInstanceService) {
        super(searchDescriptor, options);
        this.eventInstanceService = eventInstanceService;
    }

    @Override
    public long executeCount(final QueryOptions searchOptions) throws SBonitaReadException {
        return eventInstanceService.getNumberOfWaitingEvents(SWaitingEvent.class, searchOptions);
    }

    @Override
    public List<SWaitingEvent> executeSearch(final QueryOptions searchOptions) throws SBonitaReadException {
        return eventInstanceService.searchWaitingEvents(SWaitingEvent.class, searchOptions);
    }

    @Override
    public List<WaitingEvent> convertToClientObjects(final List<SWaitingEvent> serverObjects) {
        return ModelConvertor.toWaitingEvents(serverObjects);
    }

}
