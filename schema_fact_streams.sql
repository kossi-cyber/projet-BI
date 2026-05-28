--
-- PostgreSQL database dump
--

\restrict PtBlpX59gstmsQUvMQW8cnPDq6HO5jIpsrXI8bjxujT2K07ZmOYzwe7Yv9BAY8Y

-- Dumped from database version 15.18
-- Dumped by pg_dump version 18.4 (Ubuntu 18.4-1.pgdg22.04+1)

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: fact_streams; Type: TABLE; Schema: dw; Owner: kosjean
--

CREATE TABLE dw.fact_streams (
    fact_key integer NOT NULL,
    user_key integer,
    song_key integer,
    duration_seconds integer,
    streamed_at timestamp without time zone
);


ALTER TABLE dw.fact_streams OWNER TO kosjean;

--
-- Name: fact_streams_fact_key_seq; Type: SEQUENCE; Schema: dw; Owner: kosjean
--

CREATE SEQUENCE dw.fact_streams_fact_key_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE dw.fact_streams_fact_key_seq OWNER TO kosjean;

--
-- Name: fact_streams_fact_key_seq; Type: SEQUENCE OWNED BY; Schema: dw; Owner: kosjean
--

ALTER SEQUENCE dw.fact_streams_fact_key_seq OWNED BY dw.fact_streams.fact_key;


--
-- Name: fact_streams fact_key; Type: DEFAULT; Schema: dw; Owner: kosjean
--

ALTER TABLE ONLY dw.fact_streams ALTER COLUMN fact_key SET DEFAULT nextval('dw.fact_streams_fact_key_seq'::regclass);


--
-- Name: fact_streams fact_streams_pkey; Type: CONSTRAINT; Schema: dw; Owner: kosjean
--

ALTER TABLE ONLY dw.fact_streams
    ADD CONSTRAINT fact_streams_pkey PRIMARY KEY (fact_key);


--
-- Name: fact_streams fact_streams_song_key_fkey; Type: FK CONSTRAINT; Schema: dw; Owner: kosjean
--

ALTER TABLE ONLY dw.fact_streams
    ADD CONSTRAINT fact_streams_song_key_fkey FOREIGN KEY (song_key) REFERENCES dw.dim_songs(song_key);


--
-- Name: fact_streams fact_streams_user_key_fkey; Type: FK CONSTRAINT; Schema: dw; Owner: kosjean
--

ALTER TABLE ONLY dw.fact_streams
    ADD CONSTRAINT fact_streams_user_key_fkey FOREIGN KEY (user_key) REFERENCES dw.dim_users(user_key);


--
-- PostgreSQL database dump complete
--

\unrestrict PtBlpX59gstmsQUvMQW8cnPDq6HO5jIpsrXI8bjxujT2K07ZmOYzwe7Yv9BAY8Y

