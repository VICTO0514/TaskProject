package repository;

import model.Organization;
import queries.OrganizationQuery;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrganizationRepository {

    private final Connection conn;

    public OrganizationRepository(Connection conn) throws SQLException {
        this.conn = conn;
    }
                    
    public boolean create(Organization organization) throws SQLException {
    	if (findByName(organization.getName()).isPresent()) {
            return false; 
        }
        PreparedStatement ps = conn.prepareStatement(OrganizationQuery.INSERT);
        ps.setString(1, organization.getName());
        ps.setString(2, organization.getEmail());
        ps.setString(3, organization.getDescription());
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            organization.setId(rs.getInt("id")); 
            return true;
        }
        return false;
    }

    public boolean update(String name, String newDescription) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(OrganizationQuery.UPDATE);
        ps.setString(1, newDescription);
        ps.setString(2, name);
        return ps.executeUpdate() > 0;
    }

    public boolean delete(String name) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(OrganizationQuery.DELETE);
        ps.setString(1, name);
        return ps.executeUpdate() > 0;
    }

    public Optional<Organization> findByName(String name) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(OrganizationQuery.FIND_BY_NAME);
        ps.setString(1, name);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            return Optional.of(mapRow(rs));
        }
        return Optional.empty();
    }

    public List<Organization> findAll() throws SQLException {
    	PreparedStatement ps = conn.prepareStatement(OrganizationQuery.FIND_ALL);
        ResultSet rs = ps.executeQuery();
        List<Organization> list = new ArrayList<>();
        while (rs.next()) {
        	list.add(mapRow(rs));
        }
        return list;
    }
    
    private Organization mapRow(ResultSet rs) throws SQLException {
        Organization org = new Organization();
        org.setId(rs.getInt("id"));
        org.setName(rs.getString("name"));
        org.setEmail(rs.getString("email")); 
        org.setDescription(rs.getString("description"));
        return org;
    }
}
