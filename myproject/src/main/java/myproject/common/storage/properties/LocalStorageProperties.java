package myproject.common.storage.properties;

import lombok.Data;

/**
 * 本地存储配置项
 */
@Data
public class LocalStorageProperties {
	/**
	 * 本地存储路径
	 */
	private String path;
	/**
	 * 资源起始路径
	 */
	private String url = "upload";

	public String getPath() {
		java.nio.file.Path configured = java.nio.file.Paths.get(path);
		if (configured.isAbsolute()) return configured.normalize().toString();
		// Resolve relative storage against the application module, including IDE root launches.
		java.nio.file.Path cwd = java.nio.file.Paths.get(System.getProperty("user.dir"));
		if (!java.nio.file.Files.isRegularFile(cwd.resolve("pom.xml"))
				&& java.nio.file.Files.isRegularFile(cwd.resolve("myproject/pom.xml"))) {
			cwd = cwd.resolve("myproject");
		}
		return cwd.resolve(configured).toAbsolutePath().normalize().toString();
	}

	public java.io.File resolveImportFile(String value) {
		try {
			if (value == null) throw new IllegalArgumentException();
			String relative = value.startsWith("api/") ? value.substring(4) : value;
			if (!relative.startsWith(url + "/")) throw new IllegalArgumentException();
			java.nio.file.Path root = java.nio.file.Paths.get(getPath()).toRealPath();
			java.nio.file.Path file = root.resolve(relative.substring(url.length() + 1)).toRealPath();
			if (!file.startsWith(root) || !java.nio.file.Files.isRegularFile(file)
					|| !file.getFileName().toString().toLowerCase(java.util.Locale.ROOT).matches(".*\\.xlsx?")) {
				throw new IllegalArgumentException();
			}
			return file.toFile();
		} catch (java.io.IOException | IllegalArgumentException e) {
			throw new myproject.common.exception.ServerException("请选择上传目录中的Excel文件");
		}
	}
}
