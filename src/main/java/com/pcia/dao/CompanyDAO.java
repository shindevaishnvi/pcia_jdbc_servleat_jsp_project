
package com.pcia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.pcia.model.Company;
import com.pcia.util.DBConnection;

public class CompanyDAO {

    public boolean registerCompany(Connection con, Company company)
            throws SQLException {

        String sql = "INSERT INTO companies "
                   + "(company_name, company_email, company_size) "
                   + "VALUES (?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(
                sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, company.getCompanyName());
            ps.setString(2, company.getCompanyEmail());
            ps.setString(3, company.getCompanySize());

            int rows = ps.executeUpdate();

            if (rows > 0) {

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (rs.next()) {
                        company.setCompanyId(rs.getInt(1));
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public Company findById(int companyId) {
        String sql = "SELECT company_id, company_name, company_email, company_size "
                   + "FROM companies WHERE company_id = ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return null;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, companyId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Company c = new Company();
                        c.setCompanyId(rs.getInt("company_id"));
                        c.setCompanyName(rs.getString("company_name"));
                        c.setCompanyEmail(rs.getString("company_email"));
                        c.setCompanySize(rs.getString("company_size"));
                        return c;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Company> findAll() {
        List<Company> list = new ArrayList<>();
        String sql = "SELECT company_id, company_name, company_email, company_size "
                   + "FROM companies ORDER BY company_id DESC";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return list;
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Company c = new Company();
                    c.setCompanyId(rs.getInt("company_id"));
                    c.setCompanyName(rs.getString("company_name"));
                    c.setCompanyEmail(rs.getString("company_email"));
                    c.setCompanySize(rs.getString("company_size"));
                    list.add(c);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
