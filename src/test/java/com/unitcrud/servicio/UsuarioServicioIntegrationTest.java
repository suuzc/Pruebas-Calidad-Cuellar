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

    // ================= CREATE =================

    @Test
    public void testCreateUser() throws Exception {
        // Arrange
        String nombre = "Carlos Ruiz";
        String email = "carlos@correo.com";
        String password = "password123";

        // Act
        Usuario creado = usuarioServicio.createUser(nombre, email, password);

        // Assert: verifica objeto retornado y compara la tabla real contra usuario_esperado_create.xml
        assertThat(creado).isNotNull();
        assertThat(creado.getId()).isGreaterThan(0);

        ITable actualTable = DefaultColumnFilter.excludedColumnsTable(
                getActualUsuarioTable(), new String[] { "id" });
        ITable expectedTable = DefaultColumnFilter.excludedColumnsTable(
                getExpectedUsuarioTable("usuario_esperado_create.xml"), new String[] { "id" });
        Assertion.assertEquals(expectedTable, actualTable);
    }

    // ================= READ =================

    @Test
    public void testFindAllUsers() throws Exception {
        List<Usuario> usuarios = usuarioServicio.findAllUsers();
        ITable actualTable = getActualUsuarioTable();

        assertThat(usuarios).hasSize(actualTable.getRowCount());
        for (int i = 0; i < actualTable.getRowCount(); i++) {
            assertThat(usuarios.get(i).getId()).isEqualTo(((Number) actualTable.getValue(i, "id")).intValue());
            assertThat(usuarios.get(i).getNombre()).isEqualTo(actualTable.getValue(i, "nombre"));
            assertThat(usuarios.get(i).getEmail()).isEqualTo(actualTable.getValue(i, "email"));
            assertThat(usuarios.get(i).getPassword()).isEqualTo(actualTable.getValue(i, "password"));
        }
    }

    @Test
    public void testFindUserByEmail() throws Exception {
        Usuario encontrado = usuarioServicio.findUserByEmail("luis@correo.com");
        ITable actualTable = getConnection().createQueryTable("Usuario",
                "SELECT id, nombre, email, password FROM Usuario WHERE email = 'luis@correo.com'");

        assertThat(encontrado).isNotNull();
        assertThat(actualTable.getRowCount()).isEqualTo(1);
        assertThat(encontrado.getId()).isEqualTo(((Number) actualTable.getValue(0, "id")).intValue());
        assertThat(encontrado.getNombre()).isEqualTo(actualTable.getValue(0, "nombre"));
        assertThat(encontrado.getEmail()).isEqualTo(actualTable.getValue(0, "email"));
        assertThat(encontrado.getPassword()).isEqualTo(actualTable.getValue(0, "password"));
    }

    @Test
    public void testFindUserById() throws Exception {
        Usuario encontrado = usuarioServicio.findUserById(3);
        ITable actualTable = getConnection().createQueryTable("Usuario",
                "SELECT id, nombre, email, password FROM Usuario WHERE id = 3");

        assertThat(encontrado).isNotNull();
        assertThat(actualTable.getRowCount()).isEqualTo(1);
        assertThat(encontrado.getId()).isEqualTo(((Number) actualTable.getValue(0, "id")).intValue());
        assertThat(encontrado.getNombre()).isEqualTo(actualTable.getValue(0, "nombre"));
        assertThat(encontrado.getEmail()).isEqualTo(actualTable.getValue(0, "email"));
        assertThat(encontrado.getPassword()).isEqualTo(actualTable.getValue(0, "password"));
    }

    // ================= UPDATE =================

    @Test
    public void testUpdateUser() throws Exception {
        // Arrange
        Usuario datosNuevos = new Usuario("Ana Actualizada", "ana@correo.com", "nuevaClave123", 1);

        // Act
        Usuario actualizado = usuarioServicio.updateUser(datosNuevos);

        // Assert: verifica objeto retornado y compara toda la tabla real contra usuario_esperado_update.xml
        assertThat(actualizado).isNotNull();

        ITable actualTable = getActualUsuarioTable();
        ITable expectedTable = getExpectedUsuarioTable("usuario_esperado_update.xml");
        Assertion.assertEquals(expectedTable, actualTable);
    }

    // ================= DELETE =================

    @Test
    public void testDeleteUser() throws Exception {
        // Act
        boolean eliminado = usuarioServicio.deleteUser(2);

        // Assert: verifica retorno y compara toda la tabla real contra usuario_esperado_delete.xml
        assertThat(eliminado).isTrue();

        ITable actualTable = getActualUsuarioTable();
        ITable expectedTable = getExpectedUsuarioTable("usuario_esperado_delete.xml");
        Assertion.assertEquals(expectedTable, actualTable);
    }
}
