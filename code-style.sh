#!/bin/bash
# Installs code style into Android Studio / IntelliJ.

echo "Installing Snips code style configs..."

CONFIG="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )/code-style.xml"

for i in $HOME/Library/Preferences/IntelliJIdea*  \
         $HOME/Library/Preferences/IdeaIC*        \
         $HOME/Library/Preferences/AndroidStudio* \
         $HOME/.IntelliJIdea*/config              \
         $HOME/.IdeaIC*/config                    \
         $HOME/.AndroidStudio*/config
do
  if [ -d $i ]; then
    mkdir -p $i/codestyles
    cp -frv "$CONFIG" $i/codestyles
  fi
done

echo "Done."
echo ""
echo "Restart Android Studio / IntelliJ, go to preferences, and apply 'Intermarche Android'."
