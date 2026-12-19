# IPVIO, MPL-2.0. Apply to the pinned OpenVPN 3 Core client. Only accept
# framing without compression, even if a server tries to push a compressor.
set(header "openvpn/client/cliproto.hpp")
file(READ "${core_DIR}/${header}" client)
function(replace_once match replacement)
    string(FIND "${client}" "${match}" offset)
    if(offset LESS 0)
        message(FATAL_ERROR "Review Core packet framing before upgrading")
    endif()
    string(REPLACE "${match}" "${replacement}" changed "${client}")
    set(client "${changed}" PARENT_SCOPE)
endfunction()
set(push "                proto_context.process_push(received_options, *proto_context_options);")
set(check [=[
                // A compression header does not imply a compressed payload.
                for (auto &option : received_options)
                {
                    if (!option.size()) continue;
                    if (option.ref(0) == "compress" && option.size() == 1)
                        option.push_back("stub");
                    if (option.ref(0) == "comp-lzo"
                        && !(option.size() == 2 && option.ref(1) == "no"))
                        throw ErrorCode(Error::COMPRESS_ERROR, true, "Unsupported LZO compression");
                    if (option.ref(0) == "compress" && option.size() > 1
                        && !(option.size() == 2 && CompressContext::is_any_stub(CompressContext::parse_method(option.ref(1)))))
                        throw ErrorCode(Error::COMPRESS_ERROR, true, "Unsupported compression");
                }
]=])
replace_once("${push}" "${check}${push}")
replace_once("if (comp_type != CompressContext::COMP_STUBv2" "if (!CompressContext::is_any_stub(comp_type)")
replace_once("                // check for proto options\n                check_proto_warnings();" "")
replace_once("                // initialize tun/routing" "                check_proto_warnings();\n                // initialize tun/routing")
file(GENERATE OUTPUT "${CMAKE_CURRENT_BINARY_DIR}/overlay/${header}" CONTENT "${client}")
# Remove even the optional fallback decoder for unsolicited LZO packets.
target_compile_definitions(ipvio_openvpn PRIVATE NO_LZO)
