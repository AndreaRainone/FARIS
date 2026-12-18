/**
 * Porte del dominio client secondo l'Architettura Esagonale ({@code DG_11}, {@code DG_12}).
 *
 * <p>Disaccoppiano i sottosistemi applicativi del client dalle implementazioni concrete
 * di persistenza ({@code PER}) tramite {@link ArchivioPort} e del motore LLM locale
 * (LangChain4j / Ollama) tramite {@link LLMPort}.</p>
 *
 * @since 1.0
 */
package it.unisa.nc13.faris.common.port;