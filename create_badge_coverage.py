import getopt

import gitlab
import sys


def main(module):
    file_name = "coverage.txt"
    if module != "":
        file_name = f"coverage_{module}.txt"

    with open(file_name, "r") as file:
        # Read the contents of the file into a string
        text = file.read()
    # Print the contents of the file
    gl = gitlab.Gitlab('https://gitlab-ecommerce.intermarche.com',
                       private_token=os.environ.get("COVERAGE_BOT_TOKEN"))

    gl.auth()
    gl.enable_debug()
    android_project = gl.projects.get(166)
    badge_name = "Coverage"
    if module:
        badge_name = badge_name + " " + module
    for badge in android_project.badges.list(get_all=True):
        if badge.name == badge_name:
            badge.delete()
    android_project.badges.create({
        "name": badge_name,
        "link_url": "https://gitlab-ecommerce.intermarche.com/red/mobile/app-android-moninter/-/graphs/develop/charts",
        "image_url": f"https://img.shields.io/badge/Coverage_{module}-" + text + "%25-green"
    })


if __name__ == "__main__":
    if len(sys.argv) == 1:
        main("")
    else:
        print("Coverage for " + sys.argv[1])
        main(sys.argv[1])