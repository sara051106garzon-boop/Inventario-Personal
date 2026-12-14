package com.inventariopersonal.dao;

import com.inventariopersonal.model.EstadoPersona;
import com.inventariopersonal.model.Persona;
import com.inventariopersonal.util.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;

/**
 * Acceso a datos de las personas usando JPA.
 * Aquí están las consultas; las vistas nunca escriben SQL.
 */
public class PersonaDAO {

    public List<Persona> listar() {
        EntityManager em = JpaUtil.crearEntityManager();
        try {
            TypedQuery<Persona> consulta = em.createQuery(
                    "SELECT p FROM Persona p ORDER BY p.apellidos, p.nombres", Persona.class);
            return consulta.getResultList();
        } finally {
            em.close();
        }
    }

    public List<Persona> listarPorEstado(EstadoPersona estado) {
        EntityManager em = JpaUtil.crearEntityManager();
        try {
            TypedQuery<Persona> consulta = em.createQuery(
                    "SELECT p FROM Persona p WHERE p.estado = :estado ORDER BY p.apellidos, p.nombres",
                    Persona.class);
            consulta.setParameter("estado", estado);
            return consulta.getResultList();
        } finally {
            em.close();
        }
    }

    public Persona buscarPorId(Long id) {
        EntityManager em = JpaUtil.crearEntityManager();
        try {
            return em.find(Persona.class, id);
        } finally {
            em.close();
        }
    }

    public Persona buscarPorIdentificacion(String identificacion) {
        EntityManager em = JpaUtil.crearEntityManager();
        try {
            TypedQuery<Persona> consulta = em.createQuery(
                    "SELECT p FROM Persona p WHERE p.identificacion = :identificacion", Persona.class);
            consulta.setParameter("identificacion", identificacion);
            consulta.setMaxResults(1);
            List<Persona> resultado = consulta.getResultList();
            return resultado.isEmpty() ? null : resultado.get(0);
        } finally {
            em.close();
        }
    }

    /**
     * Guarda una persona nueva o actualiza una existente.
     */
    public Persona guardar(Persona persona) {
        EntityManager em = JpaUtil.crearEntityManager();
        try {
            em.getTransaction().begin();
            Persona guardada;
            if (persona.getId() == null) {
                em.persist(persona);
                guardada = persona;
            } else {
                guardada = em.merge(persona);
            }
            em.getTransaction().commit();
            return guardada;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public void eliminar(Persona persona) {
        EntityManager em = JpaUtil.crearEntityManager();
        try {
            em.getTransaction().begin();
            Persona encontrada = em.find(Persona.class, persona.getId());
            if (encontrada != null) {
                em.remove(encontrada);
            }
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}
