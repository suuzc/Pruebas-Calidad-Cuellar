package com.unitcrud.servicio;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;
import java.util.List;

import org.dbunit.Assertion;
import org.dbunit.DBTestCase;
import org.dbunit.PropertiesBasedJdbcDatabaseTester;
import org.dbunit.database.DatabaseConfig;
import org.dbunit.dataset.IDataSet;
import org.dbunit.dataset.ITable;
import org.dbunit.dataset.filter.DefaultColumnFilter;
import org.dbunit.dataset.xml.FlatXmlDataSetBuilder;
import org.dbunit.ext.mysql.MySqlDataTypeFactory;
import org.dbunit.ext.mysql.MySqlMetadataHandler;
import org.dbunit.operation.DatabaseOperation;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import com.unitcrud.dao.DAOUsuarioMySQL;
import com.unitcrud.dao.IDAOUsuario;
import com.unitcrud.modelo.Usuario;

public class UsuarioServicioIntegrationTest extends DBTestCase {

    private IDAOUsuario dao;
    private UsuarioServicio usuarioServicio;

    public UsuarioServicioIntegrationTest() {
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_DRIVER_CLASS, "com.mysql.cj.jdbc.Driver");
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_CONNECTION_URL,
                "jdbc:mysql://localhost:3307/calidadSoftware2024");
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_USERNAME, "root");
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_PASSWORD, "123456");
        System.setProperty(PropertiesBasedJdbcDatabaseTester.DBUNIT_SCHEMA, "calidadSoftware2024");
    }

    @Override
    protected IDataSet getDataSet() throws Exception {
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream("usuario_init.xml");
        return new FlatXmlDataSetBuilder()
                .setColumnSensing(true)
                .build(inputStream);
    }

    @Override
    protected void setUpDatabaseConfig(DatabaseConfig config) {
        config.setProperty(DatabaseConfig.PROPERTY_DATATYPE_FACTORY, new MySqlDataTypeFactory());
        config.setProperty(DatabaseConfig.PROPERTY_METADATA_HANDLER, new MySqlMetadataHandler());
    }

    @Override
    protected DatabaseOperation getSetUpOperation() throws Exception {
        return DatabaseOperation.CLEAN_INSERT;
    }

    @Override
    protected DatabaseOperation getTearDownOperation() throws Exception {
        return DatabaseOperation.NONE;
    }

    @Before
    @Override
    public void setUp() throws Exception {
        super.setUp();
        dao = new DAOUsuarioMySQL();
        usuarioServicio = new UsuarioServicio(dao);
    }

    @After
    @Override
    public void tearDown() throws Exception {
        super.tearDown();
    }

    private ITable getActualUsuarioTable() throws Exception {
        IDataSet databaseDataSet = getConnection().createDataSet();
        return databaseDataSet.getTable("Usuario");
    }

    private ITable getExpectedUsuarioTable(String xmlFileName) throws Exception {
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream(xmlFileName);
        IDataSet expectedDataSet = new FlatXmlDataSetBuilder()
                .setColumnSensing(true)
                .build(inputStream);
        return expectedDataSet.getTable("Usuario");
    }

    // 1. Crear un usuario : comparando xml
    @Test
    public void testCreateUser() throws Exception {
        Usuario creado = usuarioServicio.createUser("Carlos Ruiz", "carlos@correo.com", "password123");

        assertThat(creado).isNotNull();
        assertThat(creado.getId()).isGreaterThan(0);

        ITable actualTable = DefaultColumnFilter.excludedColumnsTable(
                getActualUsuarioTable(), new String[] { "id" });
        ITable expectedTable = DefaultColumnFilter.excludedColumnsTable(
                getExpectedUsuarioTable("usuario_esperado_create.xml"), new String[] { "id" });
        Assertion.assertEquals(expectedTable, actualTable);
    }

    // 2. Borrar usuario : comparando xml
    @Test
    public void testDeleteUser() throws Exception {
        boolean eliminado = usuarioServicio.deleteUser(2);

        assertThat(eliminado).isTrue();

        ITable actualTable = getActualUsuarioTable();
        ITable expectedTable = getExpectedUsuarioTable("usuario_esperado_delete.xml");
        Assertion.assertEquals(expectedTable, actualTable);
    }

    // 3. Actualizar password : comparando xml
    @Test
    public void testUpdatePassword() throws Exception {
        Usuario datosActualizar = new Usuario(null, "ana@correo.com", "nuevaClave123", 1);

        Usuario actualizado = usuarioServicio.updateUser(datosActualizar);

        assertThat(actualizado).isNotNull();
        assertThat(actualizado.getPassword()).isEqualTo("nuevaClave123");

        ITable actualTable = getActualUsuarioTable();
        ITable expectedTable = getExpectedUsuarioTable("usuario_esperado_update.xml");
        Assertion.assertEquals(expectedTable, actualTable);
    }

    // 4. Buscar por email : comparando xml
    @Test
    public void testFindUserByEmail() throws Exception {
        Usuario encontrado = usuarioServicio.findUserByEmail("luis@correo.com");

        assertThat(encontrado).isNotNull();
        assertThat(encontrado.getEmail()).isEqualTo("luis@correo.com");

        ITable actualTable = getConnection().createQueryTable("Usuario",
                "SELECT id, nombre, email, password FROM Usuario WHERE email = 'luis@correo.com'");
        ITable expectedTable = getExpectedUsuarioTable("usuario_esperado_email.xml");
        Assertion.assertEquals(expectedTable, actualTable);
    }

    // 5. Buscar todos : comparando xml
    @Test
    public void testFindAllUsers() throws Exception {
        List<Usuario> usuarios = usuarioServicio.findAllUsers();

        assertThat(usuarios).hasSize(3);

        ITable actualTable = getActualUsuarioTable();
        ITable expectedTable = getExpectedUsuarioTable("usuario_init.xml");
        Assertion.assertEquals(expectedTable, actualTable);
    }
}
