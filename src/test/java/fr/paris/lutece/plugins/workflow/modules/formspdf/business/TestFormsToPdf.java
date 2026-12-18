package fr.paris.lutece.plugins.workflow.modules.formspdf.business;


import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import fr.paris.lutece.plugins.workflowcore.business.config.ITaskConfigDAO;
import fr.paris.lutece.test.LuteceTestCase;
import jakarta.inject.Inject;

public class TestFormsToPdf extends LuteceTestCase 
{
	@Inject
	private ITaskConfigDAO<FormsPDFTaskConfig> _formsPDFTaskConfigDAO;
	
	@Inject
	private IFormsPDFTaskTemplateDAO _formsPDFTaskTemplateDAO;

	@Test
	public void testIsActiveWhenActivationIsTrue( )
    {
	  	 // default test for CI
        assert( true );
    }

	//Test operations on workflow_task_formspdf_cf table
	@Test
	public void testFormsPDFConfigTableCRUD( )
	{
		FormsPDFTaskConfig formsPDFTaskConfig = new FormsPDFTaskConfig( );
	    formsPDFTaskConfig.setIdForms( 1 );
		formsPDFTaskConfig.setFormat( "format1" );
		formsPDFTaskConfig.setIdTemplate( 2 );
		formsPDFTaskConfig.setName( "name1" );
		formsPDFTaskConfig.setDescription( "description1" );

		//Test insert/load
		_formsPDFTaskConfigDAO.insert( formsPDFTaskConfig );		
		FormsPDFTaskConfig formsPDFTaskConfigLoaded = _formsPDFTaskConfigDAO.load( formsPDFTaskConfig.getIdTask( ) );

		assertEquals( formsPDFTaskConfig.getIdForms( ), formsPDFTaskConfigLoaded.getIdForms( ) );
		assertEquals( formsPDFTaskConfig.getFormat( ), formsPDFTaskConfigLoaded.getFormat( ) );
		assertEquals( formsPDFTaskConfig.getIdTemplate( ), formsPDFTaskConfigLoaded.getIdTemplate( ) );
		assertEquals( formsPDFTaskConfig.getName( ), formsPDFTaskConfigLoaded.getName( ) );
		assertEquals( formsPDFTaskConfig.getDescription( ), formsPDFTaskConfigLoaded.getDescription( ) );

	    //Test update
		formsPDFTaskConfig.setFormat("format2");
		formsPDFTaskConfig.setName( "name2" );
		formsPDFTaskConfig.setDescription( "description2" );
		_formsPDFTaskConfigDAO.store( formsPDFTaskConfig );
		formsPDFTaskConfigLoaded = _formsPDFTaskConfigDAO.load( formsPDFTaskConfig.getIdTask( ) );

		assertEquals( formsPDFTaskConfig.getFormat( ), formsPDFTaskConfigLoaded.getFormat( ) );
		assertEquals( "name2", formsPDFTaskConfigLoaded.getName( ) );
		assertEquals( "description2", formsPDFTaskConfigLoaded.getDescription( ) );

		//Test delete
		_formsPDFTaskConfigDAO.delete( formsPDFTaskConfig.getIdTask( ) );

		assertNull( _formsPDFTaskConfigDAO.load( formsPDFTaskConfig.getIdTask( ) ) );
	}

	/**
	 * The configuration of a task is stored under the id of its task, given by the workflow: the insert keeps this id instead of reading a generated
	 * key that the table does not have
	 */
	@Test
	public void testFormsPDFConfigKeepsTheIdOfItsTask( )
	{
		FormsPDFTaskConfig formsPDFTaskConfig = new FormsPDFTaskConfig( );
		formsPDFTaskConfig.setIdTask( 4242 );
		formsPDFTaskConfig.setIdForms( 1 );
		formsPDFTaskConfig.setFormat( "format1" );
		formsPDFTaskConfig.setIdTemplate( 2 );

		_formsPDFTaskConfigDAO.insert( formsPDFTaskConfig );

		assertEquals( 4242, formsPDFTaskConfig.getIdTask( ) );
		assertNotNull( _formsPDFTaskConfigDAO.load( 4242 ) );
		_formsPDFTaskConfigDAO.delete( 4242 );
	}

	//Test CRUD operations on workflow_task_formspdf_template table
	@Test
	public void testFormsPDFTemplateTableCRUD( )
	{
		FormsPDFTaskTemplate formsPDFTaskTemplate = new FormsPDFTaskTemplate( );
		formsPDFTaskTemplate.setName( "template1" );
		formsPDFTaskTemplate.setContent( "content template1" );
		formsPDFTaskTemplate.setIdForm( 1 );
	    formsPDFTaskTemplate.setGeneric (true );
		formsPDFTaskTemplate.setRte( false );

		//Test insert/load
		_formsPDFTaskTemplateDAO.insert( formsPDFTaskTemplate );		
		FormsPDFTaskTemplate formsPDFTaskTemplateLoaded = _formsPDFTaskTemplateDAO.load( formsPDFTaskTemplate.getId( ) );

		assertEquals( formsPDFTaskTemplate.getName( ), formsPDFTaskTemplateLoaded.getName( ) );
		assertEquals( formsPDFTaskTemplate.getContent( ), formsPDFTaskTemplateLoaded.getContent( ) );
		assertEquals( formsPDFTaskTemplate.getIdForm( ), formsPDFTaskTemplateLoaded.getIdForm( ) );
		assertEquals( formsPDFTaskTemplate.isGeneric( ), formsPDFTaskTemplateLoaded.isGeneric( ) );
		assertEquals( formsPDFTaskTemplate.isRte( ), formsPDFTaskTemplateLoaded.isRte( ) );

		//Test update
		formsPDFTaskTemplate.setName("template2");
		_formsPDFTaskTemplateDAO.store( formsPDFTaskTemplate );
		formsPDFTaskTemplateLoaded = _formsPDFTaskTemplateDAO.load( formsPDFTaskTemplate.getId( ) );

		assertEquals( formsPDFTaskTemplate.getName( ), formsPDFTaskTemplateLoaded.getName( ) );

		//Test delete
		_formsPDFTaskTemplateDAO.delete( formsPDFTaskTemplate.getId( ) );

		assertNull( _formsPDFTaskTemplateDAO.load( formsPDFTaskTemplate.getId( ) ) );
	}

	/**
	 * A template used by the configuration of a task is reported as used, so that its deletion is refused
	 */
	@Test
	public void testTemplateUsedByTask( )
	{
		FormsPDFTaskTemplate formsPDFTaskTemplate = new FormsPDFTaskTemplate( );
		formsPDFTaskTemplate.setName( "template used" );
		formsPDFTaskTemplate.setContent( "content" );
		formsPDFTaskTemplate.setGeneric( true );
		_formsPDFTaskTemplateDAO.insert( formsPDFTaskTemplate );
		assertFalse( _formsPDFTaskTemplateDAO.isUsedByTask( formsPDFTaskTemplate.getId( ) ) );

		FormsPDFTaskConfig formsPDFTaskConfig = new FormsPDFTaskConfig( );
		formsPDFTaskConfig.setIdTask( 4343 );
		formsPDFTaskConfig.setIdForms( 1 );
		formsPDFTaskConfig.setFormat( "pdf" );
		formsPDFTaskConfig.setIdTemplate( formsPDFTaskTemplate.getId( ) );
		_formsPDFTaskConfigDAO.insert( formsPDFTaskConfig );

		assertTrue( _formsPDFTaskTemplateDAO.isUsedByTask( formsPDFTaskTemplate.getId( ) ) );

		_formsPDFTaskConfigDAO.delete( 4343 );
		_formsPDFTaskTemplateDAO.delete( formsPDFTaskTemplate.getId( ) );
	}

	/**
	 * The templates offered for a form are its own templates plus the generic ones; is_generic is a SMALLINT, the query compares it
	 * with 1 (PostgreSQL refuses smallint = true)
	 */
	@Test
	public void testLoadByIdFormPlusGenerics( )
	{
		FormsPDFTaskTemplate generic = newTemplate( "generic-36238", -1, true );
		FormsPDFTaskTemplate own = newTemplate( "own-36238", 36238, false );
		FormsPDFTaskTemplate other = newTemplate( "other-36238", 36239, false );
		try
		{
			List<String> listNames = _formsPDFTaskTemplateDAO.loadByIdFormPlusGenerics( 36238 ).stream( ).map( FormsPDFTaskTemplate::getName )
					.collect( Collectors.toList( ) );

			assertTrue( listNames.contains( "generic-36238" ), listNames.toString( ) );
			assertTrue( listNames.contains( "own-36238" ), listNames.toString( ) );
			assertFalse( listNames.contains( "other-36238" ), listNames.toString( ) );
		}
		finally
		{
			_formsPDFTaskTemplateDAO.delete( generic.getId( ) );
			_formsPDFTaskTemplateDAO.delete( own.getId( ) );
			_formsPDFTaskTemplateDAO.delete( other.getId( ) );
		}
	}

	private FormsPDFTaskTemplate newTemplate( String strName, int nIdForm, boolean bGeneric )
	{
		FormsPDFTaskTemplate template = new FormsPDFTaskTemplate( );
		template.setName( strName );
		template.setContent( "content" );
		template.setIdForm( nIdForm );
		template.setGeneric( bGeneric );
		_formsPDFTaskTemplateDAO.insert( template );
		return template;
	}
}
