-- liquibase formatted sql
-- changeset workflow-formspdf:update_db_workflow-formspdf-2.0.0-2.0.1.sql
-- preconditions onFail:MARK_RAN onError:WARN
DELETE FROM core_admin_right WHERE id_right = 'FORMSPDF_TEMPLATES_MANAGEMENT';
INSERT INTO core_admin_right (id_right,name,level_right,admin_url,description,is_updatable,plugin_name,id_feature_group,icon_url,documentation_url, id_order ) VALUES
    ('FORMSPDF_TEMPLATES_MANAGEMENT','module.workflow.formspdf.adminFeature.manageTemplates.name',1,'jsp/admin/plugins/workflow/modules/formspdf/ManageTemplates.jsp','module.workflow.formspdf.adminFeature.manageTemplates.description',0,'workflow-formspdf',NULL,'ti ti-template',NULL,NULL);

-- changeset workflow-formspdf:update_db_workflow-formspdf-2.0.0-2.0.1-rev1.sql
-- preconditions onFail:MARK_RAN onError:WARN
-- precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = database() AND table_name = 'workflow_task_formspdf_template' AND column_name = 'file_name'
ALTER TABLE workflow_task_formspdf_template ADD COLUMN file_name VARCHAR(350);
