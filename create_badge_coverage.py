import gitlab


def main():
    with open("coverage_total.txt", "r") as file:
        # Read the contents of the file into a string
        text = file.read()
    # Print the contents of the file
    gl = gitlab.Gitlab('https://gitlab-ecommerce.intermarche.com', private_token="glpat-G3tigtB-osNzJFjyyc5c")

    gl.auth()
    gl.enable_debug()
    android_project = gl.projects.get(166)
    for badge in android_project.badges.list(get_all=True):
        if badge.name == "Coverage":
            badge.delete()
    android_project.badges.create({
        "name": "Coverage",
        "link_url": "https://gitlab-ecommerce.intermarche.com/red/mobile/app-android-moninter/-/graphs/develop/charts",
        "image_url": "https://img.shields.io/badge/Coverage-" + text + "%25-green"
    })


if __name__ == "__main__":
    main()
