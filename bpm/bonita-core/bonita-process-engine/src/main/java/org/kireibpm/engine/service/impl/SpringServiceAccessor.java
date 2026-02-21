/**
 * Copyright (C) 2023 Bonitasoft S.A.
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
package org.kireibpm.engine.service.impl;

import org.kireibpm.engine.actor.mapping.ActorMappingService;
import org.kireibpm.engine.api.impl.resolver.BusinessArchiveArtifactsManager;
import org.kireibpm.engine.archive.ArchiveService;
import org.kireibpm.engine.authentication.GenericAuthenticationService;
import org.kireibpm.engine.authentication.GenericAuthenticationServiceAccessor;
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
import org.kireibpm.engine.service.BroadcastService;
import org.kireibpm.engine.service.InstallationService;
import org.kireibpm.engine.service.PlatformServiceAccessor;
import org.kireibpm.engine.service.ServiceAccessor;
import org.kireibpm.engine.service.ServicesResolver;
import org.kireibpm.engine.service.TenantServiceAccessor;
import org.kireibpm.engine.service.TenantServiceSingleton;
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
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.context.ApplicationContext;

public class SpringServiceAccessor
        implements ServiceAccessor, TenantServiceAccessor, PlatformServiceAccessor, PlatformInitServiceAccessor {

    protected final SpringBeanAccessor beanAccessor;

    public SpringServiceAccessor(final SpringBeanAccessor beanAccessor) {
        this.beanAccessor = beanAccessor;
    }

    @Override
    public ParentContainerResolver getParentContainerResolver() {
        return beanAccessor.getService(ParentContainerResolver.class);
    }

    @Override
    public TimeTracker getTimeTracker() {
        return beanAccessor.getService(TimeTracker.class);
    }

    @Override
    public SessionAccessor getSessionAccessor() {
        return beanAccessor.getService(SessionAccessor.class);
    }

    @Override
    public SessionService getSessionService() {
        return beanAccessor.getService(SessionService.class);
    }

    @Override
    public IdentityService getIdentityService() {
        return beanAccessor.getService(IdentityService.class);
    }

    @Override
    public IconService getIconService() {
        return beanAccessor.getService(IconService.class);
    }

    @Override
    public LoginService getLoginService() {
        return beanAccessor.getService(LoginService.class);
    }

    @Override
    public QueriableLoggerService getQueriableLoggerService() {
        return beanAccessor.getService("queriableLoggerService", QueriableLoggerService.class);
    }

    @Override
    public UserTransactionService getUserTransactionService() {
        return getTransactionService();
    }

    @Override
    public ProcessDefinitionService getProcessDefinitionService() {
        return beanAccessor.getService(ProcessDefinitionService.class);
    }

    @Override
    public ProcessInstanceService getProcessInstanceService() {
        return beanAccessor.getService(ProcessInstanceService.class);
    }

    @Override
    public ActivityInstanceService getActivityInstanceService() {
        return beanAccessor.getService(ActivityInstanceService.class);
    }

    @Override
    public BPMInstancesCreator getBPMInstancesCreator() {
        return beanAccessor.getService(BPMInstancesCreator.class);
    }

    @Override
    public FlowNodeExecutor getFlowNodeExecutor() {
        return beanAccessor.getService(FlowNodeExecutor.class);
    }

    @Override
    public ProcessExecutor getProcessExecutor() {
        return beanAccessor.getService(ProcessExecutor.class);
    }

    @Override
    public FlowNodeStateManager getFlowNodeStateManager() {
        return beanAccessor.getService(FlowNodeStateManager.class);
    }

    @Override
    public ActorMappingService getActorMappingService() {
        return beanAccessor.getService(ActorMappingService.class);
    }

    @Override
    public ArchiveService getArchiveService() {
        return beanAccessor.getService(ArchiveService.class);
    }

    @Override
    public CategoryService getCategoryService() {
        return beanAccessor.getService(CategoryService.class);
    }

    @Override
    public CommandService getCommandService() {
        return beanAccessor.getService(CommandService.class);
    }

    @Override
    public ClassLoaderService getClassLoaderService() {
        return beanAccessor.getService(ClassLoaderService.class);
    }

    @Override
    public DependencyService getDependencyService() {
        // default implementation taken from SpringTenantServiceAccessor
        return beanAccessor.getService("dependencyService", DependencyService.class);
    }

    @Override
    public DependencyService getPlatformDependencyService() {
        return beanAccessor.getService("platformDependencyService", DependencyService.class);
    }

    @Override
    public long getTenantId() {
        try {
            return ServiceAccessorFactory.getInstance().createSessionAccessor().getTenantId();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public EventInstanceService getEventInstanceService() {
        return beanAccessor.getService(EventInstanceService.class);
    }

    @Override
    public EventInstanceRepository getEventInstanceRepository() {
        return beanAccessor.getService(EventInstanceRepository.class);
    }

    @Override
    public ConnectorService getConnectorService() {
        return beanAccessor.getService("connectorService", ConnectorService.class);
    }

    @Override
    public ConnectorInstanceService getConnectorInstanceService() {
        return beanAccessor.getService(ConnectorInstanceService.class);
    }

    @Override
    public ConnectorExecutor getConnectorExecutor() {
        return beanAccessor.getService(ConnectorExecutor.class);
    }

    @Override
    public ExpressionService getExpressionService() {
        return beanAccessor.getService(ExpressionService.class);
    }

    @Override
    public DocumentService getDocumentService() {
        return beanAccessor.getService(DocumentService.class);
    }

    @Override
    public ProfileService getProfileService() {
        return beanAccessor.getService(ProfileService.class);
    }

    @Override
    public ProfilesImporter getProfilesImporter() {
        return beanAccessor.getService(ProfilesImporter.class);
    }

    @Override
    public ProfilesExporter getProfilesExporter() {
        return beanAccessor.getService(ProfilesExporter.class);
    }

    @Override
    public DataInstanceService getDataInstanceService() {
        return beanAccessor.getService(DataInstanceService.class);
    }

    @Override
    public OperationService getOperationService() {
        return beanAccessor.getService(OperationService.class);
    }

    @Override
    public ExpressionResolverService getExpressionResolverService() {
        return beanAccessor.getService(ExpressionResolverService.class);
    }

    @Override
    public SupervisorMappingService getSupervisorService() {
        return beanAccessor.getService(SupervisorMappingService.class);
    }

    @Override
    public UserFilterService getUserFilterService() {
        return beanAccessor.getService("userFilterService", UserFilterService.class);
    }

    @Override
    public SearchEntitiesDescriptor getSearchEntitiesDescriptor() {
        return beanAccessor.getService(SearchEntitiesDescriptor.class);
    }

    @Override
    public SCommentService getCommentService() {
        return beanAccessor.getService(SCommentService.class);
    }

    @Override
    public ContainerRegistry getContainerRegistry() {
        return beanAccessor.getService(ContainerRegistry.class);
    }

    @Override
    public ExternalIdentityMappingService getExternalIdentityMappingService() {
        return beanAccessor.getService(ExternalIdentityMappingService.class);
    }

    @Override
    public LockService getLockService() {
        return beanAccessor.getService(LockService.class);
    }

    @Override
    public EventsHandler getEventsHandler() {
        return beanAccessor.getService(EventsHandler.class);
    }

    @Override
    public EventService getEventService() {
        return beanAccessor.getService("platformEventService", EventService.class);
    }

    public SpringBeanAccessor getBeanAccessor() {
        return beanAccessor;
    }

    @Override
    public CacheService getCacheService() {
        return beanAccessor.getService(CacheService.class);
    }

    @Override
    public BusinessArchiveArtifactsManager getBusinessArchiveArtifactsManager() {
        return beanAccessor.getService(BusinessArchiveArtifactsManager.class);
    }

    @Override
    public WorkService getWorkService() {
        return beanAccessor.getService(WorkService.class);
    }

    @Override
    public WorkExecutorService getWorkExecutorService() {
        return beanAccessor.getService(WorkExecutorService.class);
    }

    @Override
    public SynchroService getSynchroService() {
        return beanAccessor.getService(SynchroService.class);
    }

    @Override
    public IncidentService getIncidentService() {
        return beanAccessor.getService(IncidentService.class);
    }

    @Override
    public SchedulerService getSchedulerService() {
        return beanAccessor.getService(SchedulerService.class);
    }

    @Override
    public JobService getJobService() {
        return beanAccessor.getService(JobService.class);
    }

    @Override
    public TransientDataService getTransientDataService() {
        return beanAccessor.getService(TransientDataService.class);
    }

    @Override
    public GatewayInstanceService getGatewayInstanceService() {
        return beanAccessor.getService(GatewayInstanceService.class);
    }

    @Override
    public void destroy() {
        beanAccessor.destroy();
    }

    @Override
    public <T> T lookup(final String serviceName) throws NotFoundException {
        try {

            return beanAccessor.getService(serviceName);
        } catch (NoSuchBeanDefinitionException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public <T> T lookup(final Class<T> beanClass) throws NotFoundException {
        try {

            return beanAccessor.getService(beanClass);
        } catch (NoSuchBeanDefinitionException e) {
            throw new NotFoundException(e);
        }
    }

    @Override
    public PermissionService getPermissionService() {
        return beanAccessor.getService(PermissionService.class);
    }

    @Override
    public ContractDataService getContractDataService() {
        return beanAccessor.getService(ContractDataService.class);
    }

    @Override
    public ParameterService getParameterService() {
        return beanAccessor.getService(ParameterService.class);
    }

    /**
     * might not be an available service
     */
    @Override
    public PageService getPageService() {
        return beanAccessor.getService(PageService.class);
    }

    @Override
    public ApplicationService getApplicationService() {
        return beanAccessor.getService(ApplicationService.class);
    }

    @Override
    public BusinessDataRepository getBusinessDataRepository() {
        return beanAccessor.getService(BusinessDataRepository.class);
    }

    @Override
    public BusinessDataModelRepository getBusinessDataModelRepository() {
        return beanAccessor.getService(BusinessDataModelRepository.class);
    }

    @Override
    public RefBusinessDataService getRefBusinessDataService() {
        return beanAccessor.getService(RefBusinessDataService.class);
    }

    @Override
    public GenericAuthenticationService getAuthenticationService() {
        return beanAccessor.getService(GenericAuthenticationServiceAccessor.class).getAuthenticationService();
    }

    @Override
    public ReadPersistenceService getReadPersistenceService() {
        return beanAccessor.getService("persistenceService");
    }

    @Override
    public Recorder getRecorder() {
        return beanAccessor.getService(Recorder.class);
    }

    @Override
    public BusinessArchiveService getBusinessArchiveService() {
        return beanAccessor.getService(BusinessArchiveService.class);
    }

    @Override
    public BusinessDataService getBusinessDataService() {
        return beanAccessor.getService(BusinessDataService.class);
    }

    @Override
    public FormMappingService getFormMappingService() {
        return beanAccessor.getService(FormMappingService.class);
    }

    @Override
    public PageMappingService getPageMappingService() {
        return beanAccessor.getService(PageMappingService.class);
    }

    public ProcessResourcesService getProcessResourcesService() {
        return beanAccessor.getService(ProcessResourcesService.class);
    }

    public TenantResourcesService getTenantResourcesService() {
        return beanAccessor.getService(TenantResourcesService.class);
    }

    public MessagesHandlingService getMessagesHandlingService() {
        return beanAccessor.getService(MessagesHandlingService.class);
    }

    @Override
    public ProcessInstanceInterruptor getProcessInstanceInterruptor() {
        return beanAccessor.getService(ProcessInstanceInterruptor.class);
    }

    public BPMWorkFactory getBPMWorkFactory() {
        return beanAccessor.getService(BPMWorkFactory.class);
    }

    public TechnicalUser getTechnicalUser() {
        return beanAccessor.getService(TechnicalUser.class);
    }

    @Override
    public TenantStateManager getTenantStateManager() {
        return beanAccessor.getService(TenantStateManager.class);
    }

    @Override
    public TenantServicesManager getTenantServicesManager() {
        return beanAccessor.getService(TenantServicesManager.class);
    }

    @Override
    public BPMArchiverService getBPMArchiverService() {
        return beanAccessor.getService(BPMArchiverService.class);
    }

    @Override
    public ApplicationImporter getApplicationImporter() {
        return beanAccessor.getService(ApplicationImporter.class);
    }

    @Override
    public TransactionService getTransactionService() {
        return beanAccessor.getService(TransactionService.class);
    }

    @Override
    public PlatformLoginService getPlatformLoginService() {
        return beanAccessor.getService(PlatformLoginService.class);
    }

    @Override
    public PlatformService getPlatformService() {
        return beanAccessor.getService(PlatformService.class);
    }

    @Override
    public TenantServiceAccessor getTenantServiceAccessor() {
        return TenantServiceSingleton.getInstance();
    }

    @Override
    public PlatformCommandService getPlatformCommandService() {
        return beanAccessor.getService("platformCommandService", PlatformCommandService.class);
    }

    @Override
    public PlatformSessionService getPlatformSessionService() {
        return beanAccessor.getService(PlatformSessionService.class);
    }

    @Override
    public NodeConfiguration getPlatformConfiguration() {
        return beanAccessor.getService(NodeConfiguration.class);
    }

    @Override
    public PlatformManager getPlatformManager() {
        return beanAccessor.getService(PlatformManager.class);
    }

    @Override
    public CacheService getPlatformCacheService() {
        return beanAccessor.getService(CacheService.class);
    }

    @Override
    public TemporaryContentService getTemporaryContentService() {
        return beanAccessor.getService(TemporaryContentService.class);
    }

    @Override
    public BroadcastService getBroadcastService() {
        return beanAccessor.getService(BroadcastService.class);
    }

    @Override
    public PlatformAuthenticationService getPlatformAuthenticationService() {
        return beanAccessor.getService(PlatformAuthenticationService.class);
    }

    @Override
    public ServicesResolver getServicesResolver() {
        return beanAccessor.getService(ServicesResolver.class);
    }

    @Override
    public void publishEvent(final Object event) {
        beanAccessor.getContext().publishEvent(event);
    }

    @Override
    public ApplicationContext getContext() {
        return beanAccessor.getContext();
    }

    @Override
    public PlatformRetriever getPlatformRetriever() {
        return beanAccessor.getService(PlatformRetriever.class);
    }

    @Override
    public InstallationService getInstallationService() {
        return beanAccessor.getService(InstallationService.class);
    }
}
