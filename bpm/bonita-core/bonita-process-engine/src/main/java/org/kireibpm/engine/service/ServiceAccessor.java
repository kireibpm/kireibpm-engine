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
package org.kireibpm.engine.service;

import org.kireibpm.engine.actor.mapping.ActorMappingService;
import org.kireibpm.engine.api.impl.resolver.BusinessArchiveArtifactsManager;
import org.kireibpm.engine.archive.ArchiveService;
import org.kireibpm.engine.authentication.GenericAuthenticationService;
import org.kireibpm.engine.authorization.PermissionService;
import org.kireibpm.engine.bar.BusinessArchiveService;
import org.kireibpm.engine.bpm.model.impl.BPMInstancesCreator;
import org.kireibpm.engine.business.application.ApplicationService;
import org.kireibpm.engine.business.application.importer.ApplicationImporter;
import org.kireibpm.engine.business.data.BusinessDataModelRepository;
import org.kireibpm.engine.business.data.BusinessDataRepository;
import org.kireibpm.engine.business.data.BusinessDataService;
import org.kireibpm.engine.cache.CacheService;
import org.kireibpm.engine.classloader.ClassLoaderService;
import org.kireibpm.engine.command.CommandService;
import org.kireibpm.engine.connector.ConnectorExecutor;
import org.kireibpm.engine.core.category.CategoryService;
import org.kireibpm.engine.core.connector.ConnectorInstanceService;
import org.kireibpm.engine.core.connector.ConnectorService;
import org.kireibpm.engine.core.contract.data.ContractDataService;
import org.kireibpm.engine.core.data.instance.TransientDataService;
import org.kireibpm.engine.core.document.api.DocumentService;
import org.kireibpm.engine.core.expression.control.api.ExpressionResolverService;
import org.kireibpm.engine.core.filter.UserFilterService;
import org.kireibpm.engine.core.form.FormMappingService;
import org.kireibpm.engine.core.login.LoginService;
import org.kireibpm.engine.core.login.TechnicalUser;
import org.kireibpm.engine.core.operation.OperationService;
import org.kireibpm.engine.core.platform.login.PlatformLoginService;
import org.kireibpm.engine.core.process.comment.api.SCommentService;
import org.kireibpm.engine.core.process.definition.ProcessDefinitionService;
import org.kireibpm.engine.core.process.instance.api.ActivityInstanceService;
import org.kireibpm.engine.core.process.instance.api.GatewayInstanceService;
import org.kireibpm.engine.core.process.instance.api.ProcessInstanceService;
import org.kireibpm.engine.core.process.instance.api.RefBusinessDataService;
import org.kireibpm.engine.core.process.instance.api.event.EventInstanceRepository;
import org.kireibpm.engine.core.process.instance.api.event.EventInstanceService;
import org.kireibpm.engine.data.instance.api.DataInstanceService;
import org.kireibpm.engine.data.instance.api.ParentContainerResolver;
import org.kireibpm.engine.dependency.DependencyService;
import org.kireibpm.engine.events.EventService;
import org.kireibpm.engine.exception.NotFoundException;
import org.kireibpm.engine.execution.ContainerRegistry;
import org.kireibpm.engine.execution.FlowNodeExecutor;
import org.kireibpm.engine.execution.ProcessExecutor;
import org.kireibpm.engine.execution.ProcessInstanceInterruptor;
import org.kireibpm.engine.execution.archive.BPMArchiverService;
import org.kireibpm.engine.execution.event.EventsHandler;
import org.kireibpm.engine.execution.state.FlowNodeStateManager;
import org.kireibpm.engine.execution.work.BPMWorkFactory;
import org.kireibpm.engine.expression.ExpressionService;
import org.kireibpm.engine.external.identity.mapping.ExternalIdentityMappingService;
import org.kireibpm.engine.identity.IconService;
import org.kireibpm.engine.identity.IdentityService;
import org.kireibpm.engine.incident.IncidentService;
import org.kireibpm.engine.lock.LockService;
import org.kireibpm.engine.message.MessagesHandlingService;
import org.kireibpm.engine.page.PageMappingService;
import org.kireibpm.engine.page.PageService;
import org.kireibpm.engine.parameter.ParameterService;
import org.kireibpm.engine.persistence.ReadPersistenceService;
import org.kireibpm.engine.platform.PlatformManager;
import org.kireibpm.engine.platform.PlatformRetriever;
import org.kireibpm.engine.platform.PlatformService;
import org.kireibpm.engine.platform.authentication.PlatformAuthenticationService;
import org.kireibpm.engine.platform.command.PlatformCommandService;
import org.kireibpm.engine.platform.configuration.NodeConfiguration;
import org.kireibpm.engine.platform.session.PlatformSessionService;
import org.kireibpm.engine.profile.ProfileService;
import org.kireibpm.engine.profile.ProfilesExporter;
import org.kireibpm.engine.profile.ProfilesImporter;
import org.kireibpm.engine.recorder.Recorder;
import org.kireibpm.engine.resources.ProcessResourcesService;
import org.kireibpm.engine.resources.TenantResourcesService;
import org.kireibpm.engine.scheduler.JobService;
import org.kireibpm.engine.scheduler.SchedulerService;
import org.kireibpm.engine.search.descriptor.SearchEntitiesDescriptor;
import org.kireibpm.engine.services.QueriableLoggerService;
import org.kireibpm.engine.session.SessionService;
import org.kireibpm.engine.sessionaccessor.SessionAccessor;
import org.kireibpm.engine.supervisor.mapping.SupervisorMappingService;
import org.kireibpm.engine.synchro.SynchroService;
import org.kireibpm.engine.temporary.content.TemporaryContentService;
import org.kireibpm.engine.tenant.TenantServicesManager;
import org.kireibpm.engine.tenant.TenantStateManager;
import org.kireibpm.engine.tracking.TimeTracker;
import org.kireibpm.engine.transaction.TransactionService;
import org.kireibpm.engine.transaction.UserTransactionService;
import org.kireibpm.engine.work.WorkExecutorService;
import org.kireibpm.engine.work.WorkService;
import org.springframework.context.ApplicationContext;

/**
 * @author Matthieu Chaffotte
 */
public interface ServiceAccessor {

    long getTenantId();

    ParentContainerResolver getParentContainerResolver();

    SessionService getSessionService();

    IdentityService getIdentityService();

    IconService getIconService();

    LoginService getLoginService();

    QueriableLoggerService getQueriableLoggerService();

    UserTransactionService getUserTransactionService();

    ProcessDefinitionService getProcessDefinitionService();

    ProcessInstanceService getProcessInstanceService();

    ActivityInstanceService getActivityInstanceService();

    BPMInstancesCreator getBPMInstancesCreator();

    FlowNodeExecutor getFlowNodeExecutor();

    ProcessExecutor getProcessExecutor();

    FlowNodeStateManager getFlowNodeStateManager();

    ActorMappingService getActorMappingService();

    ArchiveService getArchiveService();

    CategoryService getCategoryService();

    ExpressionService getExpressionService();

    CommandService getCommandService();

    ClassLoaderService getClassLoaderService();

    DependencyService getDependencyService();

    DependencyService getPlatformDependencyService();

    EventInstanceService getEventInstanceService();

    EventInstanceRepository getEventInstanceRepository();

    ConnectorService getConnectorService();

    ConnectorInstanceService getConnectorInstanceService();

    DocumentService getDocumentService();

    ProfileService getProfileService();

    ProfilesImporter getProfilesImporter();

    ProfilesExporter getProfilesExporter();

    DataInstanceService getDataInstanceService();

    TransientDataService getTransientDataService();

    ExpressionResolverService getExpressionResolverService();

    OperationService getOperationService();

    SupervisorMappingService getSupervisorService();

    ExternalIdentityMappingService getExternalIdentityMappingService();

    UserFilterService getUserFilterService();

    SearchEntitiesDescriptor getSearchEntitiesDescriptor();

    SCommentService getCommentService();

    ContainerRegistry getContainerRegistry();

    LockService getLockService();

    EventsHandler getEventsHandler();

    EventService getEventService();

    ConnectorExecutor getConnectorExecutor();

    CacheService getCacheService();

    BusinessArchiveArtifactsManager getBusinessArchiveArtifactsManager();

    WorkService getWorkService();

    WorkExecutorService getWorkExecutorService();

    SessionAccessor getSessionAccessor();

    SynchroService getSynchroService();

    IncidentService getIncidentService();

    SchedulerService getSchedulerService();

    JobService getJobService();

    <T> T lookup(String serviceName) throws NotFoundException;

    <T> T lookup(Class<T> beanClass) throws NotFoundException;

    GatewayInstanceService getGatewayInstanceService();

    void destroy();

    TimeTracker getTimeTracker();

    PermissionService getPermissionService();

    ContractDataService getContractDataService();

    ParameterService getParameterService();

    PageService getPageService();

    ApplicationService getApplicationService();

    FormMappingService getFormMappingService();

    BusinessDataRepository getBusinessDataRepository();

    BusinessDataService getBusinessDataService();

    BusinessDataModelRepository getBusinessDataModelRepository();

    RefBusinessDataService getRefBusinessDataService();

    PageMappingService getPageMappingService();

    GenericAuthenticationService getAuthenticationService();

    ReadPersistenceService getReadPersistenceService();

    Recorder getRecorder();

    BusinessArchiveService getBusinessArchiveService();

    ProcessResourcesService getProcessResourcesService();

    TenantResourcesService getTenantResourcesService();

    MessagesHandlingService getMessagesHandlingService();

    ProcessInstanceInterruptor getProcessInstanceInterruptor();

    BPMWorkFactory getBPMWorkFactory();

    TechnicalUser getTechnicalUser();

    TenantStateManager getTenantStateManager();

    TenantServicesManager getTenantServicesManager();

    BPMArchiverService getBPMArchiverService();

    ApplicationImporter getApplicationImporter();

    PlatformService getPlatformService();

    PlatformLoginService getPlatformLoginService();

    TransactionService getTransactionService();

    TenantServiceAccessor getTenantServiceAccessor();

    PlatformSessionService getPlatformSessionService();

    PlatformCommandService getPlatformCommandService();

    NodeConfiguration getPlatformConfiguration();

    PlatformManager getPlatformManager();

    CacheService getPlatformCacheService();

    TemporaryContentService getTemporaryContentService();

    BroadcastService getBroadcastService();

    PlatformAuthenticationService getPlatformAuthenticationService();

    ServicesResolver getServicesResolver();

    void publishEvent(Object event);

    ApplicationContext getContext();

    PlatformRetriever getPlatformRetriever();

    InstallationService getInstallationService();
}
