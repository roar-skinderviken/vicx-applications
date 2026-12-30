import {Avatar, Dropdown, DropdownDivider, DropdownHeader, DropdownItem} from "flowbite-react"
import {signOut} from "next-auth/react"

import fallbackProfileImage from "@/assets/images/profile.png"
import {SessionUser} from "@/types/authTypes"
import {signOutOptions} from "@/components/navbar/navbarConstants"
import Link from "next/link"

const SignedInMenu = ({user}: { user: SessionUser }) => {
    const {image, name, email} = user

    return <Dropdown
        arrowIcon={false}
        inline
        label={
            <Avatar
                alt="User settings"
                img={image || fallbackProfileImage.src}
                rounded/>}>
        <DropdownHeader>
            <span className="block text-sm">{name}</span>
            {email && <span className="block truncate text-sm font-medium">{email}</span>}
        </DropdownHeader>
        <DropdownItem as={Link} href="/user/dashboard">Dashboard</DropdownItem>
        <DropdownDivider/>
        <DropdownItem onClick={
            async () => await signOut(signOutOptions)
        }>Sign out</DropdownItem>
    </Dropdown>
}

export default SignedInMenu