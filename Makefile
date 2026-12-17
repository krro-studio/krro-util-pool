.PHONY: gen-gpg gpg gpg-armor

GPG_KEY := ABCD1234EF567890

gen-gpg:
	gpg --full-generate-key

gpg:
	gpg --list-secret-keys --keyid-format long

gpg-armor:
	gpg --armor --export-secret-keys $GPG_KEY > gpg-private-key.asc