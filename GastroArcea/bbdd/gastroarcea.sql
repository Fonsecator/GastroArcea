CREATE OR REPLACE FUNCTION public.generar_codigo_invitacion_grupo()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path TO 'public'
AS $function$
DECLARE
v_codigo text;
BEGIN
IF NEW.codigo_invitacion IS NULL OR trim(NEW.codigo_invitacion) = '' THEN
LOOP
v_codigo := 'GA-' || upper(substr(md5(random()::text || clock_timestamp()::text), 1, 6));
EXIT WHEN NOT EXISTS (
SELECT 1 FROM public.grupo WHERE codigo_invitacion = v_codigo
);
END LOOP;
NEW.codigo_invitacion := v_codigo;
END IF;
RETURN NEW;
END;
$function$
;
CREATE OR REPLACE FUNCTION public.asociar_creador_a_grupo()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path TO 'public'
AS $function$
BEGIN
IF NEW.creator IS NOT NULL THEN
INSERT INTO public."usuariosGrupo" (grupo, usuario)
VALUES (NEW.id, NEW.creator)
ON CONFLICT (grupo, usuario) DO NOTHING;
END IF;
RETURN NEW;
END;
$function$
;
CREATE OR REPLACE FUNCTION public.crear_grupo_personal_nuevo_usuario()
RETURNS trigger
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path TO 'public'
AS $function$
BEGIN
INSERT INTO public.grupo (nombre, creator)
VALUES ('Personal', NEW.id);
RETURN NEW;
END;
$function$
;
CREATE OR REPLACE FUNCTION public.unirse_a_grupo(p_codigo text)
RETURNS bigint
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path TO 'public'
AS $function$
DECLARE
v_grupo_id bigint;
BEGIN
SELECT id INTO v_grupo_id
FROM public.grupo
WHERE upper(trim(codigo_invitacion)) = upper(trim(p_codigo));

IF v_grupo_id IS NULL THEN
RAISE EXCEPTION 'Código de invitación no válido';
END IF;

IF EXISTS (
SELECT 1 FROM public.grupo WHERE id = v_grupo_id AND lower(trim(nombre)) = 'personal'
) THEN
RAISE EXCEPTION 'No es posible unirse a un grupo personal';
END IF;

INSERT INTO public."usuariosGrupo" (grupo, usuario)
VALUES (v_grupo_id, auth.uid())
ON CONFLICT (grupo, usuario) DO NOTHING;

RETURN v_grupo_id;
END;
$function$
;
CREATE OR REPLACE FUNCTION public.obtener_miembros_grupo(p_grupo_id bigint)
RETURNS TABLE(usuario_id uuid, display_name text, es_creador boolean)
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path TO 'public'
AS $function$
BEGIN
IF NOT EXISTS (
SELECT 1 FROM public."usuariosGrupo"
WHERE grupo = p_grupo_id AND usuario = auth.uid()
) THEN
RAISE EXCEPTION 'No tienes permiso para ver los miembros de este grupo';
END IF;

RETURN QUERY
SELECT
ug.usuario AS usuario_id,
COALESCE(
u.raw_user_meta_data ->> 'display_name',
split_part(u.email, '@', 1)
)::text AS display_name,
(g.creator = ug.usuario) AS es_creador
FROM public."usuariosGrupo" ug
JOIN public.grupo g ON g.id = ug.grupo
JOIN auth.users u ON u.id = ug.usuario
WHERE ug.grupo = p_grupo_id
ORDER BY es_creador DESC, display_name ASC;
END;
$function$
;
CREATE TRIGGER trg_generar_codigo_grupo BEFORE INSERT ON public.grupo FOR EACH ROW EXECUTE FUNCTION generar_codigo_invitacion_grupo();
CREATE TRIGGER trg_asociar_creador_grupo AFTER INSERT ON public.grupo FOR EACH ROW EXECUTE FUNCTION asociar_creador_a_grupo();
CREATE POLICY "Enable insert for authenticated users only" ON public.experiencias FOR INSERT TO authenticated USING () WITH CHECK (true);
CREATE POLICY experiencias_delete ON public.experiencias FOR DELETE TO authenticated USING ((creador = auth.uid()));
CREATE POLICY experiencias_select ON public.experiencias FOR SELECT TO authenticated USING (true);
CREATE POLICY experiencias_update ON public.experiencias FOR UPDATE TO authenticated USING ((creador = auth.uid())) WITH CHECK ((creador = auth.uid()));
CREATE POLICY "Salir de un grupo" ON public."usuariosGrupo" FOR DELETE TO authenticated USING (((usuario = auth.uid()) AND (NOT (EXISTS ( SELECT 1
FROM grupo g
WHERE ((g.id = "usuariosGrupo".grupo) AND (lower(TRIM(BOTH FROM g.nombre)) = 'personal'::text)))))));
CREATE POLICY "Ver participantes de mis grupos" ON public."usuariosGrupo" FOR SELECT TO authenticated USING ((EXISTS ( SELECT 1
FROM "usuariosGrupo" ug
WHERE ((ug.grupo = "usuariosGrupo".grupo) AND (ug.usuario = auth.uid())))));
CREATE POLICY "imagenesExperiencia_delete" ON public."imagenesExperiencia" FOR DELETE TO authenticated USING ((EXISTS ( SELECT 1
FROM experiencias e
WHERE ((e.id = "imagenesExperiencia".id_experiencia) AND (e.creador = auth.uid())))));
CREATE POLICY "imagenesExperiencia_insert" ON public."imagenesExperiencia" FOR INSERT TO authenticated USING () WITH CHECK (true);
CREATE POLICY "imagenesExperiencia_select" ON public."imagenesExperiencia" FOR SELECT TO authenticated USING (true);
CREATE POLICY "imagenesExperiencia_update" ON public."imagenesExperiencia" FOR UPDATE TO authenticated USING ((EXISTS ( SELECT 1
FROM experiencias e
WHERE ((e.id = "imagenesExperiencia".id_experiencia) AND (e.creador = auth.uid()))))) WITH CHECK ((EXISTS ( SELECT 1
FROM experiencias e
WHERE ((e.id = "imagenesExperiencia".id_experiencia) AND (e.creador = auth.uid())))));
CREATE POLICY "Crear grupos nuevos" ON public.grupo FOR INSERT TO authenticated USING () WITH CHECK (((creator = auth.uid()) AND (lower(TRIM(BOTH FROM nombre)) <> 'personal'::text)));
CREATE POLICY "Eliminar grupo solo si es creador y no es personal" ON public.grupo FOR DELETE TO authenticated USING (((creator = auth.uid()) AND (lower(TRIM(BOTH FROM nombre)) <> 'personal'::text)));
CREATE POLICY "Modificar nombre solo si es creador y no es personal" ON public.grupo FOR UPDATE TO authenticated USING (((creator = auth.uid()) AND (lower(TRIM(BOTH FROM nombre)) <> 'personal'::text))) WITH CHECK (((creator = auth.uid()) AND (lower(TRIM(BOTH FROM nombre)) <> 'personal'::text)));
CREATE POLICY "Seleccionar grupos propios o compartidos" ON public.grupo FOR SELECT TO authenticated USING (((creator = auth.uid()) OR (EXISTS ( SELECT 1
FROM "usuariosGrupo" ug
WHERE ((ug.grupo = grupo.id) AND (ug.usuario = auth.uid()))))));