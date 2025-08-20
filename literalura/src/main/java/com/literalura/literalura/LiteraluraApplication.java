package com.literalura.literalura;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Autowired;

import com.literalura.literalura.service.CatalogService;

import java.util.Locale;
import java.util.Scanner;

@SpringBootApplication
@ComponentScan(basePackages = "com.literalura.literalura") // busca @Service/@Component aquí
@EnableJpaRepositories(basePackages = "com.literalura.literalura.repository") // busca repos aquí
@EntityScan(basePackages = "com.literalura.literalura.model") // busca @Entity aquí
public class LiteraluraApplication implements CommandLineRunner {

	@Autowired
	private CatalogService catalog;

	public static void main(String[] args) {
		SpringApplication.run(LiteraluraApplication.class, args);
	}

	@Override
	public void run(String... args) {
		mostrarMenu();
	}

	private void mostrarMenu() {
		Scanner sc = new Scanner(System.in);
		boolean salir = false;

		while (!salir) {
			System.out.println("\n=== LiterAlura ===");
			System.out.println("1) Buscar libro por título (API Gutendex) y guardar");
			System.out.println("2) Listar todos los libros guardados");
			System.out.println("3) Listar libros por idioma (código: en, es, pt, fr)");
			System.out.println("4) Listar autores");
			System.out.println("5) Listar autores vivos en un año");
			System.out.println("6) Cantidad de libros por idioma");
			System.out.println("7) Salir");
			System.out.print("Elige una opción: ");

			String opcion = sc.nextLine().trim();

			switch (opcion) {
				case "1" -> buscarYGuardarLibro(sc);
				case "2" -> listarLibros();
				case "3" -> listarLibrosPorIdioma(sc);
				case "4" -> listarAutores();
				case "5" -> listarAutoresVivosEnAnio(sc);
				case "6" -> contarLibrosPorIdioma(sc);
				case "7" -> {
					salir = true;
					System.out.println("¡Hasta luego!");
				}
				default -> System.out.println("Opción inválida. Intenta nuevamente.");
			}
		}
	}

	private void buscarYGuardarLibro(Scanner sc) {
		System.out.print("Ingresa el título del libro a buscar: ");
		String titulo = sc.nextLine().trim();
		if (titulo.isEmpty()) {
			System.out.println("Título vacío. Operación cancelada.");
			return;
		}
		catalog.searchAndSaveFirstBookByTitle(titulo)
				.ifPresentOrElse(
						book -> System.out.println("\nGuardado / encontrado:\n" + book),
						() -> System.out.println("No se encontró un resultado para ese título en Gutendex.")
				);
	}

	private void listarLibros() {
		var libros = catalog.listAllBooks();
		if (libros.isEmpty()) {
			System.out.println("No hay libros guardados aún.");
			return;
		}
		System.out.println("\n--- Libros ---");
		libros.forEach(System.out::println);
	}

	private void listarLibrosPorIdioma(Scanner sc) {
		System.out.print("Código de idioma (ej: en, es, pt, fr): ");
		String code = sc.nextLine().trim().toLowerCase(Locale.ROOT);
		var libros = catalog.findBooksByLanguage(code);
		if (libros.isEmpty()) {
			System.out.println("No se encontraron libros en el idioma '" + code + "'.");
			return;
		}
		System.out.println("\n--- Libros en '" + code + "' ---");
		libros.forEach(System.out::println);
	}

	private void listarAutores() {
		var autores = catalog.listAllAuthors();
		if (autores.isEmpty()) {
			System.out.println("No hay autores guardados aún.");
			return;
		}
		System.out.println("\n--- Autores ---");
		autores.forEach(a -> System.out.println(a.toString()));
	}

	private void listarAutoresVivosEnAnio(Scanner sc) {
		System.out.print("Ingresa un año (ej: 1850): ");
		String input = sc.nextLine().trim();
		try {
			int year = Integer.parseInt(input);
			var autores = catalog.findAuthorsAliveInYear(year);
			if (autores.isEmpty()) {
				System.out.println("No se encontraron autores vivos en el año " + year + ".");
				return;
			}
			System.out.println("\n--- Autores vivos en " + year + " ---");
			autores.forEach(a -> System.out.println(a.toString()));
		} catch (NumberFormatException e) {
			System.out.println("Año inválido. Debe ser un número entero.");
		}
	}

	private void contarLibrosPorIdioma(Scanner sc) {
		System.out.print("Código de idioma (ej: en, es, pt, fr): ");
		String code = sc.nextLine().trim().toLowerCase(Locale.ROOT);
		long count = catalog.countBooksByLanguage(code);
		System.out.println("Cantidad de libros en '" + code + "': " + count);
	}
}
