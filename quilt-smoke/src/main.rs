use mc_launcher_core::prelude::*;
use std::{
    error::Error,
    fs,
    io::{Error as IoError, ErrorKind},
    path::{Path, PathBuf},
    process::Command,
};

fn copy_mods(
    source: &Path,
    destination: &Path,
) -> std::result::Result<(), Box<dyn Error>> {
    fs::create_dir_all(destination)?;
    for entry in fs::read_dir(source)? {
        let entry = entry?;
        let path = entry.path();
        if path.extension().is_some_and(|extension| extension == "jar") {
            let target = destination.join(entry.file_name());
            fs::copy(&path, &target)?;
            println!("Installed test mod: {}", target.display());
        }
    }
    Ok(())
}

fn main() -> std::result::Result<(), Box<dyn Error>> {
    let mut args = std::env::args().skip(1);
    let minecraft_version = args.next().ok_or_else(|| {
        IoError::new(ErrorKind::InvalidInput, "Missing Minecraft version")
    })?;
    let workspace = PathBuf::from(args.next().ok_or_else(|| {
        IoError::new(ErrorKind::InvalidInput, "Missing workspace path")
    })?);

    let minecraft_dir = workspace.join(".quilt-smoke-minecraft");
    let game_dir = workspace.join("build/quilt-smoke/game");
    let dependency_mods = workspace.join("build/quilt-smoke/mods");
    let launcher = Launcher::new(&minecraft_dir);

    println!("Installing Quilt Loader for Minecraft {minecraft_version}...");
    let installation = launcher.install(InstallRequest {
        minecraft_version,
        loader: Some(LoaderSpec::Quilt {
            version: LoaderVersion::Latest,
        }),
        java: JavaInstallPolicy::Auto,
    })?;

    copy_mods(&dependency_mods, &game_dir.join("mods"))?;

    println!("Preparing Quilt client {}...", installation.version_id);
    let version = launcher.load_version(&installation.version_id)?;
    let command = launcher.build_launch_command_from_version(
        &version,
        LaunchOptions {
            account: Account::offline("DarknessUtilsCI"),
            game_directory: Some(game_dir),
            ..Default::default()
        },
    )?;

    println!("Launching Minecraft with Quilt Loader...");
    let status = Command::new(&command.executable)
        .args(&command.args)
        .current_dir(&command.working_dir)
        .status()?;

    if !status.success() {
        return Err(IoError::other(format!(
            "Quilt client exited with status {status}"
        ))
        .into());
    }

    Ok(())
}
