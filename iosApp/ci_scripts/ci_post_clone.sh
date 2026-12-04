#!/bin/sh
set -e

repository="$CI_PRIMARY_REPOSITORY_PATH"
bksd_ref="$(cat "$repository/bksd.ref")"

git clone https://github.com/burakkarabekir/bksd.git "$repository/../bksd"
git -C "$repository/../bksd" checkout "$bksd_ref"

brew install openjdk@21
mkdir -p "$HOME/Library/Java/JavaVirtualMachines"
ln -sfn "$(brew --prefix openjdk@21)/libexec/openjdk.jdk" "$HOME/Library/Java/JavaVirtualMachines/openjdk-21.jdk"
