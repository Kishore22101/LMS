package com.lms.web.repo;

import com.lms.web.model.Member;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MemberRepository {

    private final JdbcTemplate jdbc;

    private static final RowMapper<Member> MAPPER = (rs, rowNum) -> {
        Member m = new Member();
        m.setId(rs.getInt("id"));
        m.setName(rs.getString("name"));
        m.setEmail(rs.getString("email"));
        m.setPhone(rs.getString("phone"));
        m.setMembershipDate(rs.getString("membership_date"));
        m.setStatus(rs.getString("status"));
        return m;
    };

    public MemberRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Member> findAll() {
        return jdbc.query("SELECT * FROM members ORDER BY name", MAPPER);
    }

    public List<Member> findActive() {
        return jdbc.query("SELECT * FROM members WHERE status='ACTIVE' ORDER BY name", MAPPER);
    }

    public List<Member> search(String query) {
        String like = "%" + query + "%";
        return jdbc.query("SELECT * FROM members WHERE name LIKE ? OR email LIKE ? OR phone LIKE ? ORDER BY name",
            MAPPER, like, like, like);
    }

    public Member findById(int id) {
        List<Member> rows = jdbc.query("SELECT * FROM members WHERE id=?", MAPPER, id);
        return rows.isEmpty() ? null : rows.getFirst();
    }

    public int countAll() {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM members", Integer.class);
        return count == null ? 0 : count;
    }

    public void insert(Member m) {
        jdbc.update("INSERT INTO members(name,email,phone,membership_date,status) VALUES (?,?,?,?,?)",
            m.getName(), m.getEmail(), m.getPhone(), m.getMembershipDate(), m.getStatus());
    }

    public boolean update(Member m) {
        return jdbc.update("UPDATE members SET name=?,email=?,phone=?,status=? WHERE id=?",
            m.getName(), m.getEmail(), m.getPhone(), m.getStatus(), m.getId()) > 0;
    }

    public boolean delete(int id) {
        return jdbc.update("DELETE FROM members WHERE id=?", id) > 0;
    }
}
